package academy.aws;

import java.util.*;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

final class DynamoCatalogo {
    private DynamoCatalogo() {}
    static boolean habilitado() {
        String tabla = System.getenv("DYNAMODB_TABLE_NAME");
        return tabla != null && !tabla.isBlank();
    }
    private static final class Cliente {
        static final DynamoDbClient DB = DynamoDbClient.create();
    }
    private static String tabla() { return System.getenv("DYNAMODB_TABLE_NAME"); }
    private static Map<String, AttributeValue> clave(String id) {
        return Map.of("id", AttributeValue.builder().s(id).build());
    }
    private static Map<String, AttributeValue> item(String id, String nombre, String precio) {
        return Map.of("id", AttributeValue.builder().s(id).build(),
            "nombre", AttributeValue.builder().s(nombre).build(),
            "precio", AttributeValue.builder().n(precio).build());
    }
    static Map<String, AttributeValue> consultar(String id) {
        return Cliente.DB.getItem(GetItemRequest.builder().tableName(tabla())
            .key(clave(id)).consistentRead(true).build()).item();
    }
    static List<Map<String, AttributeValue>> listar() {
        var items = new ArrayList<Map<String, AttributeValue>>();
        Cliente.DB.scanPaginator(ScanRequest.builder().tableName(tabla())
            .consistentRead(true).build()).items().forEach(items::add);
        return items;
    }
    static boolean guardar(String id, String nombre, String precio, boolean crear) {
        try {
            Cliente.DB.putItem(PutItemRequest.builder().tableName(tabla())
                .item(item(id,nombre,precio))
                .conditionExpression(crear ? "attribute_not_exists(id)" : "attribute_exists(id)").build());
            return true;
        } catch (ConditionalCheckFailedException ex) { return false; }
    }
}
