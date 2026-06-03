package com.portal.devconnect.spec;

import com.portal.devconnect.dto.portal.ApiDetailResponse;
import com.portal.devconnect.dto.portal.ApiEndpointDoc;
import com.portal.devconnect.exception.BadRequestException;
import com.portal.devconnect.model.ApiProduct;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class ApiSpecCatalogService {

    private static final List<String> HTTP_METHODS = List.of("get", "post", "put", "patch", "delete", "options", "head");

    private final ObjectMapper jsonMapper = new ObjectMapper();
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    private final Map<String, ApiProduct> productsById = new HashMap<>();
    private final Map<String, ApiDetailResponse> detailsById = new HashMap<>();
    private final Map<String, Integer> orderByApiId = new HashMap<>();

    @PostConstruct
    public void init() throws IOException {
        loadSpecs();
    }

    public List<ApiProduct> getCatalog() {
        return productsById.values().stream()
                .sorted(Comparator
                        .<ApiProduct>comparingInt(product -> orderByApiId.getOrDefault(product.getId(), Integer.MAX_VALUE))
                        .thenComparing(ApiProduct::getName))
                .toList();
    }

    public ApiDetailResponse getDetails(String apiId) {
        ApiDetailResponse detail = detailsById.get(apiId);
        if (detail == null) {
            throw new BadRequestException("Unknown API id: " + apiId);
        }
        return detail;
    }

    public String getApiName(String apiId) {
        ApiProduct product = productsById.get(apiId);
        if (product == null) {
            throw new BadRequestException("Unknown API id: " + apiId);
        }
        return product.getName();
    }

    private void loadSpecs() throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        CatalogMetadata catalogMetadata = loadCatalogMetadata(resolver);

        List<Resource> resources = new ArrayList<>();
        resources.addAll(List.of(resolver.getResources("classpath:/apispecs/*.json")));
        resources.addAll(List.of(resolver.getResources("classpath:/apispecs/*.yaml")));
        resources.addAll(List.of(resolver.getResources("classpath:/apispecs/*.yml")));

        for (Resource resource : resources) {
            String filename = resource.getFilename();
            if ("catalog.json".equals(filename)) {
                continue;
            }
            parseResource(resource, catalogMetadata);
        }

        if (productsById.isEmpty()) {
            throw new IllegalStateException("No API specification files found in classpath:/apispecs");
        }
    }

    private CatalogMetadata loadCatalogMetadata(PathMatchingResourcePatternResolver resolver) throws IOException {
        Resource resource = resolver.getResource("classpath:/apispecs/catalog.json");
        if (!resource.exists()) {
            return new CatalogMetadata();
        }

        try (InputStream inputStream = resource.getInputStream()) {
            JsonNode root = jsonMapper.readTree(inputStream);
            JsonNode apisNode = root.get("apis");
            if (apisNode == null || !apisNode.isArray()) {
                return new CatalogMetadata();
            }

            CatalogMetadata metadata = new CatalogMetadata();
            for (JsonNode apiNode : apisNode) {
                CatalogEntry entry = new CatalogEntry();
                entry.id = readText(apiNode, "id", "");
                entry.spec = readText(apiNode, "spec", "");
                entry.title = readText(apiNode, "title", "");
                entry.description = readText(apiNode, "description", "");
                entry.plan = readText(apiNode, "plan", "");
                entry.version = readText(apiNode, "version", "");
                entry.order = apiNode.has("order") ? apiNode.path("order").asInt(Integer.MAX_VALUE) : Integer.MAX_VALUE;

                if (!entry.id.isBlank()) {
                    metadata.byId.put(entry.id, entry);
                }
                if (!entry.spec.isBlank()) {
                    metadata.bySpecFilename.put(entry.spec, entry);
                }
            }
            return metadata;
        }
    }

    private void parseResource(Resource resource, CatalogMetadata catalogMetadata) throws IOException {
        String filename = resource.getFilename();
        if (filename == null) {
            return;
        }

        boolean yaml = filename.endsWith(".yaml") || filename.endsWith(".yml");
        JsonNode root;
        try (InputStream inputStream = resource.getInputStream()) {
            root = yaml ? yamlMapper.readTree(inputStream) : jsonMapper.readTree(inputStream);
        }

        String defaultApiId = slugify(stripExtension(filename));
        CatalogEntry catalogEntry = catalogMetadata.bySpecFilename.get(filename);
        if (catalogEntry == null) {
            catalogEntry = catalogMetadata.byId.get(defaultApiId);
        }

        String apiId = (catalogEntry != null && !catalogEntry.id.isBlank()) ? catalogEntry.id : defaultApiId;
        String title = firstNonBlank(
                catalogEntry == null ? "" : catalogEntry.title,
                readText(root, "info", "title", ""),
                apiId
        );
        String description = firstNonBlank(
                catalogEntry == null ? "" : catalogEntry.description,
                readText(root, "info", "description", ""),
                "No description provided."
        );
        String version = firstNonBlank(
                catalogEntry == null ? "" : catalogEntry.version,
                readText(root, "info", "version", ""),
                "v1"
        );
        String plan = firstNonBlank(
                catalogEntry == null ? "" : catalogEntry.plan,
                readText(root, "x-plan", ""),
                "Standard"
        );

        List<String> flow = readStringList(root.get("x-flow"));
        if (flow.isEmpty()) {
            flow = List.of(
                    "Authenticate and call the endpoint with required params.",
                    "Portal validates request payload and contract.",
                    "Receive structured response for your integration workflow."
            );
        }

        List<ApiEndpointDoc> endpoints = parseEndpoints(root);
        if (endpoints.isEmpty()) {
            return;
        }

        String basePath = inferBasePath(root, endpoints);

        ApiProduct product = new ApiProduct(
                apiId,
                title,
                description,
                basePath,
                version,
                plan
        );

        ApiDetailResponse detailResponse = new ApiDetailResponse(
                apiId,
                title,
                description,
                description,
                flow,
                endpoints,
                basePath,
                version,
                plan
        );

        productsById.put(apiId, product);
        detailsById.put(apiId, detailResponse);
        orderByApiId.put(apiId, catalogEntry == null ? Integer.MAX_VALUE : catalogEntry.order);
    }

    private List<ApiEndpointDoc> parseEndpoints(JsonNode root) {
        List<ApiEndpointDoc> endpoints = new ArrayList<>();
        JsonNode paths = root.get("paths");
        if (paths == null || !paths.isObject()) {
            return endpoints;
        }

        boolean isSwagger2 = root.has("swagger") && readText(root, "swagger", "").startsWith("2");
        JsonNode schemas = isSwagger2 ? root.path("definitions") : root.path("components").path("schemas");

        Iterator<Map.Entry<String, JsonNode>> pathIterator = paths.fields();
        while (pathIterator.hasNext()) {
            Map.Entry<String, JsonNode> pathEntry = pathIterator.next();
            String path = pathEntry.getKey();
            JsonNode pathNode = pathEntry.getValue();

            List<JsonNode> commonParameters = readArray(pathNode.get("parameters"));

            for (String method : HTTP_METHODS) {
                JsonNode operation = pathNode.get(method);
                if (operation == null || operation.isMissingNode()) {
                    continue;
                }

                List<JsonNode> operationParameters = new ArrayList<>(commonParameters);
                operationParameters.addAll(readArray(operation.get("parameters")));

                EndpointData endpointData = isSwagger2
                        ? parseSwagger2Endpoint(operation, operationParameters, schemas)
                        : parseOpenApiEndpoint(operation, operationParameters, schemas);
                String operationId = firstNonBlank(
                        readText(operation, "operationId", ""),
                        method.toLowerCase(Locale.ROOT) + "-" + slugify(path)
                );

                endpoints.add(new ApiEndpointDoc(
                        operationId,
                        method.toUpperCase(Locale.ROOT),
                        path,
                        endpointData.purpose,
                        endpointData.requestBody,
                        endpointData.responseBody,
                        endpointData.pathParams,
                        endpointData.queryParams,
                        endpointData.responseFields
                ));
            }
        }

        return endpoints;
    }

    private EndpointData parseOpenApiEndpoint(JsonNode operation, List<JsonNode> parameters, JsonNode schemas) {
        EndpointData data = new EndpointData();
        data.purpose = readText(operation, "summary", "");
        if (data.purpose.isBlank()) {
            data.purpose = readText(operation, "description", "No endpoint description provided.");
        }

        fillParams(parameters, data.pathParams, data.queryParams);

        JsonNode requestBody = operation.get("requestBody");
        data.requestBody = extractBodyExample(requestBody == null ? null : requestBody.get("content"), schemas);

        JsonNode responses = operation.get("responses");
        JsonNode response = pickSuccessResponse(responses);
        JsonNode content = response == null ? null : response.get("content");
        data.responseBody = extractBodyExample(content, schemas);
        data.responseFields = extractResponseFields(content, schemas);

        return data;
    }

    private EndpointData parseSwagger2Endpoint(JsonNode operation, List<JsonNode> parameters, JsonNode schemas) {
        EndpointData data = new EndpointData();
        data.purpose = readText(operation, "summary", "");
        if (data.purpose.isBlank()) {
            data.purpose = readText(operation, "description", "No endpoint description provided.");
        }

        fillParams(parameters, data.pathParams, data.queryParams);

        data.requestBody = "No request body";
        for (JsonNode parameter : parameters) {
            if (!"body".equals(readText(parameter, "in", ""))) {
                continue;
            }

            JsonNode schema = parameter.get("schema");
            String schemaText = renderSchema(schema, schemas);
            data.requestBody = schemaText.isBlank() ? "No request body" : schemaText;
            break;
        }

        JsonNode responses = operation.get("responses");
        JsonNode response = pickSuccessResponse(responses);
        JsonNode schema = response == null ? null : response.get("schema");
        String schemaText = renderSchema(schema, schemas);
        data.responseBody = schemaText.isBlank() ? "No response body example available" : schemaText;
        data.responseFields = extractResponseFieldsFromSchema(schema, schemas);

        return data;
    }

    private void fillParams(List<JsonNode> parameters, List<String> pathParams, List<String> queryParams) {
        for (JsonNode parameter : parameters) {
            String name = readText(parameter, "name", "param");
            String in = readText(parameter, "in", "");
            String description = readText(parameter, "description", "");
            boolean required = parameter.path("required").asBoolean(false);

            String line = name + (required ? " (required)" : "") + (description.isBlank() ? "" : " - " + description);
            if ("path".equals(in)) {
                pathParams.add(line);
            }
            if ("query".equals(in)) {
                queryParams.add(line);
            }
        }
    }

    private JsonNode pickSuccessResponse(JsonNode responses) {
        if (responses == null || !responses.isObject()) {
            return null;
        }

        Iterator<Map.Entry<String, JsonNode>> fields = responses.fields();
        JsonNode fallback = null;
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();
            String status = entry.getKey();
            if (status.startsWith("2")) {
                return entry.getValue();
            }
            if (fallback == null) {
                fallback = entry.getValue();
            }
        }

        return fallback;
    }

    private String extractBodyExample(JsonNode contentNode, JsonNode schemas) {
        if (contentNode == null || !contentNode.isObject()) {
            return "No request body";
        }

        JsonNode mediaType = firstMediaType(contentNode);

        if (mediaType == null || mediaType.isMissingNode()) {
            return "No request body";
        }

        JsonNode example = mediaType.get("example");
        if (example != null && !example.isMissingNode()) {
            return pretty(example);
        }

        JsonNode examples = mediaType.get("examples");
        if (examples != null && examples.isObject() && examples.fields().hasNext()) {
            JsonNode first = examples.fields().next().getValue().get("value");
            if (first != null && !first.isMissingNode()) {
                return pretty(first);
            }
        }

        JsonNode schema = mediaType.get("schema");
        String schemaText = renderSchema(schema, schemas);
        return schemaText.isBlank() ? "No request body" : schemaText;
    }

    private List<String> extractResponseFields(JsonNode contentNode, JsonNode schemas) {
        if (contentNode == null || !contentNode.isObject()) {
            return List.of();
        }

        JsonNode mediaType = firstMediaType(contentNode);
        if (mediaType == null || mediaType.isMissingNode()) {
            return List.of();
        }

        JsonNode example = mediaType.get("example");
        if (example != null && !example.isMissingNode()) {
            return collectExampleFields(example);
        }

        JsonNode examples = mediaType.get("examples");
        if (examples != null && examples.isObject() && examples.fields().hasNext()) {
            JsonNode first = examples.fields().next().getValue().get("value");
            if (first != null && !first.isMissingNode()) {
                return collectExampleFields(first);
            }
        }

        return extractResponseFieldsFromSchema(mediaType.get("schema"), schemas);
    }

    private List<String> extractResponseFieldsFromSchema(JsonNode schema, JsonNode schemas) {
        if (schema == null || schema.isMissingNode()) {
            return List.of();
        }

        Set<String> fields = new LinkedHashSet<>();
        collectSchemaFields(resolveRef(schema, schemas), "", schemas, fields);
        return List.copyOf(fields);
    }

    private List<String> collectExampleFields(JsonNode example) {
        Set<String> fields = new LinkedHashSet<>();
        collectExampleFields(example, "", fields);
        return List.copyOf(fields);
    }

    private void collectExampleFields(JsonNode node, String prefix, Set<String> fields) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            if (!prefix.isBlank()) {
                fields.add(prefix);
            }
            return;
        }

        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> iterator = node.fields();
            if (!iterator.hasNext() && !prefix.isBlank()) {
                fields.add(prefix);
                return;
            }
            while (iterator.hasNext()) {
                Map.Entry<String, JsonNode> field = iterator.next();
                String childPrefix = prefix.isBlank() ? field.getKey() : prefix + "." + field.getKey();
                collectExampleFields(field.getValue(), childPrefix, fields);
            }
            return;
        }

        if (node.isArray()) {
            String arrayPrefix = prefix.isBlank() ? "items[]" : prefix + "[]";
            if (node.isEmpty()) {
                fields.add(arrayPrefix);
                return;
            }
            collectExampleFields(node.get(0), arrayPrefix, fields);
            return;
        }

        if (!prefix.isBlank()) {
            fields.add(prefix);
        }
    }

    private void collectSchemaFields(JsonNode schema, String prefix, JsonNode schemas, Set<String> fields) {
        JsonNode resolved = resolveRef(schema, schemas);
        if (resolved == null || resolved.isMissingNode()) {
            if (!prefix.isBlank()) {
                fields.add(prefix);
            }
            return;
        }

        String type = readText(resolved, "type", "");
        if ("array".equals(type)) {
            String arrayPrefix = prefix.isBlank() ? "items[]" : prefix + "[]";
            JsonNode items = resolved.get("items");
            if (items == null || items.isMissingNode()) {
                fields.add(arrayPrefix);
                return;
            }
            collectSchemaFields(items, arrayPrefix, schemas, fields);
            return;
        }

        JsonNode properties = resolved.get("properties");
        if ("object".equals(type) || (properties != null && properties.isObject())) {
            if (properties == null || !properties.isObject() || !properties.fields().hasNext()) {
                if (!prefix.isBlank()) {
                    fields.add(prefix);
                }
                return;
            }
            Iterator<Map.Entry<String, JsonNode>> iterator = properties.fields();
            while (iterator.hasNext()) {
                Map.Entry<String, JsonNode> field = iterator.next();
                String childPrefix = prefix.isBlank() ? field.getKey() : prefix + "." + field.getKey();
                collectSchemaFields(field.getValue(), childPrefix, schemas, fields);
            }
            return;
        }

        if (!prefix.isBlank()) {
            fields.add(prefix);
        }
    }

    private JsonNode firstMediaType(JsonNode contentNode) {
        return contentNode.has("application/json")
                ? contentNode.get("application/json")
                : contentNode.elements().hasNext() ? contentNode.elements().next() : null;
    }

    private String renderSchema(JsonNode schema, JsonNode schemas) {
        if (schema == null || schema.isMissingNode()) {
            return "";
        }

        JsonNode resolved = resolveRef(schema, schemas);
        if (resolved == null || resolved.isMissingNode()) {
            return "";
        }

        JsonNode example = resolved.get("example");
        if (example != null && !example.isMissingNode()) {
            return pretty(example);
        }

        String type = readText(resolved, "type", "");
        if ("object".equals(type) || resolved.has("properties")) {
            Map<String, Object> object = new HashMap<>();
            JsonNode properties = resolved.get("properties");
            if (properties != null && properties.isObject()) {
                Iterator<Map.Entry<String, JsonNode>> fields = properties.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> field = fields.next();
                    object.put(field.getKey(), renderTypeHint(resolveRef(field.getValue(), schemas)));
                }
            }
            try {
                return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
            } catch (JsonProcessingException e) {
                return object.toString();
            }
        }

        if ("array".equals(type)) {
            JsonNode items = resolveRef(resolved.get("items"), schemas);
            return "[" + renderTypeHint(items) + "]";
        }

        return "<" + (type.isBlank() ? "value" : type) + ">";
    }

    private String renderTypeHint(JsonNode node) {
        if (node == null || node.isMissingNode()) {
            return "value";
        }

        String type = readText(node, "type", "");
        if ("array".equals(type)) {
            return "[" + renderTypeHint(node.get("items")) + "]";
        }
        if ("object".equals(type) || node.has("properties")) {
            return "object";
        }
        if (!type.isBlank()) {
            return type;
        }
        return "value";
    }

    private JsonNode resolveRef(JsonNode node, JsonNode schemas) {
        if (node == null || node.isMissingNode()) {
            return node;
        }

        JsonNode ref = node.get("$ref");
        if (ref == null || ref.isMissingNode()) {
            return node;
        }

        String refPath = ref.asText();
        String[] parts = refPath.split("/");
        String schemaName = parts[parts.length - 1];
        JsonNode resolved = schemas.get(schemaName);
        return resolved == null ? node : resolved;
    }

    private String inferBasePath(JsonNode root, List<ApiEndpointDoc> endpoints) {
        JsonNode servers = root.get("servers");
        if (servers != null && servers.isArray() && !servers.isEmpty()) {
            return readText(servers.get(0), "url", endpoints.get(0).getPath());
        }

        String swaggerBasePath = readText(root, "basePath", "");
        if (!swaggerBasePath.isBlank()) {
            return swaggerBasePath;
        }

        return endpoints.get(0).getPath();
    }

    private List<JsonNode> readArray(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }

        List<JsonNode> values = new ArrayList<>();
        for (JsonNode element : node) {
            values.add(element);
        }
        return values;
    }

    private List<String> readStringList(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }

        List<String> values = new ArrayList<>();
        for (JsonNode item : node) {
            if (item.isTextual()) {
                values.add(item.asText());
            }
        }
        return values;
    }

    private String pretty(JsonNode node) {
        try {
            return jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (JsonProcessingException e) {
            return node.toString();
        }
    }

    private String stripExtension(String filename) {
        int index = filename.lastIndexOf('.');
        return index > 0 ? filename.substring(0, index) : filename;
    }

    private String slugify(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private String readText(JsonNode node, String field, String fallback) {
        if (node == null || node.isMissingNode()) {
            return fallback;
        }
        JsonNode value = node.get(field);
        if (value == null || value.isMissingNode() || value.isNull()) {
            return fallback;
        }
        return value.asText();
    }

    private String readText(JsonNode node, String first, String second, String fallback) {
        if (node == null || node.isMissingNode()) {
            return fallback;
        }
        JsonNode nested = node.get(first);
        if (nested == null || nested.isMissingNode()) {
            return fallback;
        }
        return readText(nested, second, fallback);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private static class EndpointData {
        private String purpose;
        private String requestBody;
        private String responseBody;
        private final List<String> pathParams = new ArrayList<>();
        private final List<String> queryParams = new ArrayList<>();
        private List<String> responseFields = List.of();
    }

    private static class CatalogEntry {
        private String id;
        private String spec;
        private String title;
        private String description;
        private String plan;
        private String version;
        private int order;
    }

    private static class CatalogMetadata {
        private final Map<String, CatalogEntry> byId = new HashMap<>();
        private final Map<String, CatalogEntry> bySpecFilename = new HashMap<>();
    }
}
