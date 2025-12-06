# 📄 Generador de Reportes Standalone con QR Manual

Sistema de generación de reportes PDF/Excel/Word con códigos QR usando JasperReports y ZXing.

## 🎯 Características

- ✅ Generación de reportes en múltiples formatos (PDF, XLSX, DOCX, CSV)
- ✅ Códigos QR generados manualmente con ZXing (sin extensiones problemáticas)
- ✅ Conexión directa a MySQL
- ✅ JAR ejecutable standalone
- ✅ Sin dependencias de servidores de aplicaciones

## 📋 Requisitos

- **JDK 11 o superior**
- **Apache Maven 3.6+**
- **MySQL 8.0+** (con base de datos configurada)
- **Linux/Unix** (o Windows con ajustes de rutas)

## 📁 Estructura del Proyecto

```
reportes-standalone/
├── pom.xml
├── build-and-run.sh
├── README.md
├── src/
│   └── main/
│       ├── java/
│       │   └── com/ob/erp/
│       │       ├── entities/
│       │       │   └── FacturaDetalleItem.java
│       │       ├── facades/
│       │       │   └── FacturaDataService.java
│       │       ├── services/
│       │       │   ├── ReporteService.java
│       │       │   └── ReporteServiceImpl.java
│       │       ├── reportes/
│       │       │   └── GeneradorReportePrincipal.java
│       │       └── utils/
│       │           ├── CsvConverter.java
│       │           └── QRCodeGenerator.java  ⭐ NUEVA
│       └── resources/
│           ├── FacturaConsumidorFinal.jrxml  ⭐ MODIFICADO
│           └── jasperreports_extension.properties  ⭐ NUEVA
└── target/
    └── reportes-standalone-1.0.0.jar
```

## 🔧 Configuración Inicial

### 1. Clonar/Crear el Proyecto

```bash
mkdir reportes-standalone
cd reportes-standalone
```

### 2. Copiar Archivos

Copia todos los archivos proporcionados en sus respectivas ubicaciones:

- `pom.xml` → raíz del proyecto
- `build-and-run.sh` → raíz del proyecto
- Archivos `.java` → `src/main/java/com/ob/erp/...`
- `FacturaConsumidorFinal.jrxml` → `src/main/resources/`
- `jasperreports_extension.properties` → `src/main/resources/`

### 3. Modificar JRXML (IMPORTANTE)

En `FacturaConsumidorFinal.jrxml`, **REEMPLAZAR** el componente QR:

```xml
<!-- ❌ ELIMINAR ESTO: -->
<componentElement>
    <jr:QRCode>
        <jr:codeExpression><![CDATA[$P{qr_url}]]></jr:codeExpression>
    </jr:QRCode>
</componentElement>

<!-- ✅ USAR ESTO: -->
<image hAlign="Center" vAlign="Middle" onErrorType="Blank">
    <reportElement x="458" y="14" width="96" height="75" uuid="45559449-31a7-4281-8533-69987aaa9467">
        <printWhenExpression><![CDATA[$P{qr_image_path} != null]]></printWhenExpression>
    </reportElement>
    <imageExpression><![CDATA[$P{qr_image_path}]]></imageExpression>
</image>
```

También **ELIMINAR** en la raíz del JRXML:
```xml
xmlns:jr="http://jasperreports.sourceforge.net/jasperreports/components"
```

### 4. Configurar Base de Datos

En `FacturaDataService.java`, ajusta si es necesario:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/dboberp_prev";
private static final String DB_USER = "root";
private static final String DB_PASS = "DebianLinux2014";
```

### 5. Preparar Directorios

```bash
# Crear directorios necesarios
sudo mkdir -p /opt/LogosEmpresa
sudo mkdir -p /opt/dte

# Copiar logos
sudo cp tu_logo.png /opt/LogosEmpresa/1.png
sudo cp logo_pie.png /opt/LogosEmpresa/logo_pie.png
sudo cp piensa_verde.png /opt/LogosEmpresa/PiensaVerde.png

# Dar permisos
sudo chmod -R 755 /opt/LogosEmpresa
sudo chmod -R 777 /opt/dte
```

## 🚀 Compilación y Ejecución

### Opción 1: Script Automático (Recomendado)

```bash
chmod +x build-and-run.sh
./build-and-run.sh
```

### Opción 2: Maven Manual

```bash
# Limpiar y compilar
mvn clean package

# Ejecutar
java -jar target/reportes-standalone-1.0.0.jar 65 pdf
```

## 📖 Uso

### Sintaxis Básica

```bash
java -jar reportes-standalone-1.0.0.jar [ID_FACTURA] [FORMATO]
```

### Ejemplos

```bash
# PDF (por defecto)
java -jar reportes-standalone-1.0.0.jar 65 pdf

# Excel
java -jar reportes-standalone-1.0.0.jar 65 xlsx

# Word
java -jar reportes-standalone-1.0.0.jar 65 docx

# CSV
java -jar reportes-standalone-1.0.0.jar 65 csv

# Con más memoria
java -Xmx1024m -jar reportes-standalone-1.0.0.jar 65 pdf

# Sin argumentos (usa defaults)
java -jar reportes-standalone-1.0.0.jar
```

### Salida

Los reportes se generan en: `./reportes_generados/`

Ejemplo: `reportes_generados/FacturaConsumidorFinal_65.pdf`

## 🔍 Verificación

### Verificar JAR Compilado

```bash
# Ver tamaño (debe ser ~30-40 MB)
du -h target/reportes-standalone-1.0.0.jar

# Verificar ZXing
jar tf target/reportes-standalone-1.0.0.jar | grep zxing

# Verificar JRXML
jar tf target/reportes-standalone-1.0.0.jar | grep jrxml

# Verificar QRCodeGenerator
jar tf target/reportes-standalone-1.0.0.jar | grep QRCodeGenerator
```

### Verificar QR Generado

Los archivos QR temporales se crean en:
```bash
ls -la /tmp/qr_facturas/
```

O en:
```bash
ls -la $TMPDIR/qr_facturas/  # en macOS
```

## 🐛 Solución de Problemas

### Error: "ClassNotFoundException: ZXing..."

**Solución:**
```bash
mvn clean
rm -rf ~/.m2/repository/com/google/zxing
mvn package -U
```

### Error: "Template JRXML no encontrado"

**Verificar:**
```bash
ls -la src/main/resources/FacturaConsumidorFinal.jrxml
```

**Debe estar** en `src/main/resources/`, NO en subdirectorios.

### Error: Base de Datos

```bash
# Probar conexión
mysql -u root -p -h localhost dboberp_prev

# Verificar stored procedures
SHOW PROCEDURE STATUS WHERE Db = 'dboberp_prev';
```

### QR no aparece en el PDF

1. Verificar que `codigoGeneracion` existe en la BD
2. Revisar logs para ver si se generó el QR
3. Verificar permisos en `/tmp/qr_facturas/`

### OutOfMemoryError

```bash
# Aumentar memoria
java -Xmx2048m -jar reportes-standalone-1.0.0.jar 65 pdf
```

### Warnings de JasperReports

Los warnings sobre extensiones **son normales** con esta configuración:
```
GRAVE: Error instantiating extensions registry for zxing
GRAVE: Error instantiating extensions registry for barcode4j
```

Estos errores son **esperados** porque usamos QR manual en lugar de los componentes.

## 📊 Archivos Generados

### Durante Compilación
- `target/reportes-standalone-1.0.0.jar` - JAR ejecutable
- `target/classes/` - Clases compiladas

### Durante Ejecución
- `reportes_generados/FacturaConsumidorFinal_[ID].[formato]` - Reporte final
- `/tmp/qr_facturas/qr_factura_[ID].png` - QR temporal
- Logs en consola

## 🔐 Seguridad

### Credenciales de Base de Datos

**NO** incluyas credenciales reales en el código en producción. Usa variables de entorno:

```java
private static final String DB_URL = System.getenv("DB_URL");
private static final String DB_USER = System.getenv("DB_USER");
private static final String DB_PASS = System.getenv("DB_PASS");
```

Ejecutar:
```bash
export DB_URL="jdbc:mysql://localhost:3306/dboberp_prev"
export DB_USER="root"
export DB_PASS="tu_password"
java -jar reportes-standalone-1.0.0.jar 65 pdf
```

## 📈 Rendimiento

- **Primera ejecución**: ~5-10 segundos (compilación JRXML)
- **Ejecuciones subsecuentes**: ~2-3 segundos
- **Tamaño JAR**: ~35-40 MB
- **Memoria recomendada**: 512 MB - 1 GB

## 🎨 Personalización

### Cambiar Color del QR

En `QRCodeGenerator.java`:
```java
private static final int QR_COLOR = 0xFF0C4516; // Cambiar este valor
```

### Cambiar Tamaño del QR

En `QRCodeGenerator.java`:
```java
private static final int DEFAULT_SIZE = 250; // Cambiar tamaño en píxeles
```

## 📞 Soporte

Si encuentras errores:

1. Revisar logs en consola
2. Verificar configuración de BD
3. Comprobar que el JRXML fue modificado correctamente
4. Verificar que todas las clases fueron copiadas

## ✅ Checklist Final

- [ ] JDK 11+ instalado
- [ ] Maven instalado
- [ ] MySQL accesible
- [ ] pom.xml copiado
- [ ] Todas las clases .java copiadas
- [ ] JRXML modificado (componente QR → imagen)
- [ ] jasperreports_extension.properties creado
- [ ] Directorios /opt/ creados
- [ ] Logos copiados
- [ ] `mvn package` exitoso
- [ ] JAR generado (~35 MB)
- [ ] Prueba de ejecución exitosa

---

**Versión:** 1.0.0  
**Fecha:** Diciembre 2025  
**Tecnologías:** Java 11, JasperReports 6.20.6, ZXing 3.5.2, MySQL 8.0