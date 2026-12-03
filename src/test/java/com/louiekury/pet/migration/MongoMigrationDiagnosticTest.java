package com.louiekury.pet.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class MongoMigrationDiagnosticTest {
    @Test
    void reportsNestedMongoCodeWithoutExposingErrorMessages() throws Exception {
        URL[] urls = Arrays.stream(System.getProperty("pet.mongoMigrationClasspath").split(File.pathSeparator))
            .map(File::new).map(file -> {
                try { return file.toURI().toURL(); } catch (java.net.MalformedURLException e) { throw new AssertionError(e); }
            }).toArray(URL[]::new);
        try (var loader = new URLClassLoader(urls, ClassLoader.getPlatformClassLoader())) {
            Class<?> main = loader.loadClass("com.louiekury.pet.migration.MongoMigrationMain");
            Class<?> mongo = loader.loadClass("com.mongodb.MongoException");
            Throwable cause = (Throwable) mongo.getConstructor(int.class, String.class)
                .newInstance(8000, "authentication failed secret mongodb+srv://user:password@example");
            var method = main.getDeclaredMethod("diagnostic", Throwable.class);
            method.setAccessible(true);
            String result = (String) method.invoke(null, new IllegalStateException("private", cause));
            assertThat(result).contains("설정 확인", "IllegalStateException", "MongoException", "코드=8000", "인증 실패")
                .doesNotContain("secret", "password", "private", "mongodb+srv");
            Throwable denied = (Throwable) mongo.getConstructor(int.class, String.class)
                .newInstance(8000, "listDatabases command not allowed; not authorized action [find] on [admin.secret]");
            assertThat((String) method.invoke(null, denied)).contains("명령 또는 기능 허용되지 않음", "권한 부족", "[listDatabases]", "[작업=find]", "[대상=admin]")
                .doesNotContain("secret", "command not allowed");
        }
    }
}
