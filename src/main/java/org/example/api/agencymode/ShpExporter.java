package org.example.api.agencymode;




import org.geotools.data.FeatureWriter;
import org.geotools.data.Transaction;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.shapefile.ShapefileDataStoreFactory;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;


import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ShpExporter {
    private static String esriWkt = "GEOGCS[\"GCS_WGS_1984\",DATUM[\"D_WGS_1984\",SPHEROID[\"WGS_1984\",6378137.0,298.257223563]],PRIMEM[\"Greenwich\",0.0],UNIT[\"Degree\",0.0174532925199433]]";

    public static void main(String[] args) throws Exception {
        // 1. 生成shp文件
        String shpDir = "D:/output/shpdir";
        String shpName = "points";
        String shpPath = shpDir + "/" + shpName + ".shp";
        Files.createDirectories(Paths.get(shpDir));
        createShapefile(shpPath);

        // 2. 压缩为zip
        String zipPath = "D:/output/points.zip";
        zipShapefile(shpDir, shpName, zipPath);
        deleteDirectory(Paths.get(shpDir));
        System.out.println("Shapefile 已生成并压缩到: " + zipPath);
    }

    // 创建一个采用CGCS2000坐标系的点类型shp文件
    public static <ShapefileIndexer> void createShapefile(String shpFilePath) throws Exception {
        // 1. 定义FeatureType
        SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
        builder.setName("Location");

        // CGCS2000坐标系（EPSG:4490）
/*		CoordinateReferenceSystem crs = CRS.decode("EPSG:4490", true);
		builder.setCRS(crs);*/

        builder.setCRS(DefaultGeographicCRS.WGS84); // WGS84

/*		CoordinateReferenceSystem crs = CRS.parseWKT(esriWkt);
		builder.setCRS(crs);*/
        builder.add("the_geom", Point.class);
        builder.add("name", String.class);
        final SimpleFeatureType TYPE = builder.buildFeatureType();

        // 2. 创建DataStore
        File newFile = new File(shpFilePath);
        Map<String, Serializable> params = new HashMap<>();
        params.put("url", newFile.toURI().toURL());
        params.put("create spatial index", Boolean.TRUE); // 生成 sbn/sbx*/
        ShapefileDataStoreFactory dataStoreFactory = new ShapefileDataStoreFactory();
        ShapefileDataStore newDataStore = (ShapefileDataStore) dataStoreFactory.createDataStore(
                params
        );
        newDataStore.setIndexCreationEnabled(true); // 自动生成.sbn/.sbx
        newDataStore.setIndexed( true);
        // 正确设置空间索引参数 (在创建DataStore后设置)
        newDataStore.createSchema(TYPE);
        newDataStore.setCharset(StandardCharsets.UTF_8); // UTF-8编码

        // 3. 写入Feature
        GeometryFactory geometryFactory = new GeometryFactory();
        try (FeatureWriter<SimpleFeatureType, SimpleFeature> writer =
                     newDataStore.getFeatureWriterAppend(Transaction.AUTO_COMMIT)) {
            // 示例：写入两个点
            Object[] attributes1 = new Object[]{
                    geometryFactory.createPoint(new Coordinate(116.391, 39.907)), // 北京
                    "北京"
            };
            SimpleFeature feature1 = writer.next();
            feature1.setAttributes(attributes1);
            writer.write();

            Object[] attributes2 = new Object[]{
                    geometryFactory.createPoint(new Coordinate(121.4737, 31.2304)), // 上海
                    "上海"
            };
            SimpleFeature feature2 = writer.next();
            feature2.setAttributes(attributes2);
            writer.write();
        }
        newDataStore.dispose();
        // 4. 写入 .cpg 文件（指定编码为UTF-8）
        writeCpgFile(shpFilePath, "UTF-8");
        writePrjFile(shpFilePath);

    }

    // 写入 .cpg 文件
    public static void writeCpgFile(String shpFilePath, String charset) throws IOException {
        String cpgPath = shpFilePath.substring(0, shpFilePath.lastIndexOf('.')) + ".CPG";
        try (Writer writer = new OutputStreamWriter(Files.newOutputStream(Paths.get(cpgPath)), StandardCharsets.UTF_8)) {
            writer.write(charset);
        }
    }

    // 覆盖 .prj 文件
    public static void writePrjFile(String shpFilePath) throws IOException {
        String prjPath = shpFilePath.substring(0, shpFilePath.lastIndexOf('.')) + ".prj";

        try (Writer writer = new OutputStreamWriter(Files.newOutputStream(Paths.get(prjPath)), StandardCharsets.UTF_8)) {
            writer.write(esriWkt);
        }
    }
    public static void deleteDirectory(Path path) throws IOException {
        if (path.equals(Paths.get("D:/"))) {
            throw new IOException("禁止删除根目录!");
        }
        if (Files.exists(path)) {
            Files.walk(path)
                    .sorted(Comparator.reverseOrder())
                    .forEach(file -> {
                        try {
                            Files.delete(file);
                        } catch (IOException e) {
                            System.err.println("删除失败: " + file + " - " + e.getMessage());
                        }
                    });
        }
    }
    // 压缩shp相关文件为zip
    public static void zipShapefile(String shpDir, String shpName, String zipPath) throws IOException {
        String[] exts = {".shp", ".shx", ".dbf", ".prj", ".cpg", ".sbn", ".sbx"};
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(Paths.get(zipPath)))) {
            for (String ext : exts) {
                Path filePath = Paths.get(shpDir, shpName + ext);
                if (Files.exists(filePath)) {
                    ZipEntry entry = new ZipEntry(filePath.getFileName().toString());
                    zos.putNextEntry(entry);
                    Files.copy(filePath, zos);
                    zos.closeEntry();
                }
            }
        }
    }
}