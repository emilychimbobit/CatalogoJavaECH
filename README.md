# Catálogo Java 21 — Día 5

## Compilación y carga manual
GitHub Actions → Catálogo Java · CI → Run workflow. Descarga el artefacto catalogo-lambda.zip y comprueba que contiene lib/catalogo.jar y los JAR del SDK. Si la descarga tiene un ZIP externo, extrae el ZIP interno antes de subirlo a Lambda. Runtime Java 21; handler `academy.aws.CatalogoHandler::handleRequest`. No hay despliegue continuo ni OIDC.

En local, con JDK 21 y Maven:
```sh
mvn package dependency:copy-dependencies
java -cp "target/classes:target/dependency/*" academy.aws.DemoLocal 40 con-prefijo
```
En Windows reemplaza el separador : del classpath por ;. Sin DYNAMODB_TABLE_NAME se conserva el modo TXT.

## DynamoDB
Crea una tabla catalogo-productos en la región de Lambda, con clave de partición id de tipo String, sin sort key. Agrega un elemento con id (String) 100, nombre (String) Laptop y precio (Number) 850. No se insertan automáticamente los productos iniciales del TXT.
Configura DYNAMODB_TABLE_NAME=catalogo-productos en Lambda. Agrega al rol de ejecución una política como esta, reemplazando REGION y CUENTA:
```json
{"Version":"2012-10-17","Statement":[{"Effect":"Allow","Action":["dynamodb:GetItem","dynamodb:Scan","dynamodb:PutItem"],"Resource":"arn:aws:dynamodb:REGION:CUENTA:table/catalogo-productos"}]}
```
No uses claves de acceso. Prueba GET /productos/100; cambia el precio desde DynamoDB y vuelve a consultar. POST y PUT conservan el contrato anterior (id numérico en JSON, nombre y precio; id String en DynamoDB). PUT reemplaza los atributos del producto. El listado usa Scan, apropiado para esta práctica pequeña, no para grandes catálogos.

## ALB
Crea un target group de tipo Lambda, registra la función y permite elasticloadbalancing.amazonaws.com invocarla, restringiendo el permiso al ARN del target group. Crea un ALB con listener HTTP y el target group como destino; utiliza dos subredes de distintas zonas. No habilites multi-value headers en el target group para este ejemplo. Prueba el DNS por HTTP con /productos/100. No expongas datos reales. Elimina el ALB y target group al terminar para evitar costos.

## Secrets Manager
La ruta GET /catalogo/estado-integracion de API Gateway usa la extensión de Secrets Manager y CATALOGO_SECRET_ARN. No se requieren secretos para DynamoDB.

## Rutas
GET /productos, GET /productos/{id}, POST /productos, PUT /productos/{id}; también GET /?id=100 y PUT /?id=100. POST recibe id, nombre y precio. PUT recibe nombre y precio. 
