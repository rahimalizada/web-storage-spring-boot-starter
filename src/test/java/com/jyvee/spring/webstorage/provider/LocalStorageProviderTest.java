/*
 * Copyright (c) 2023-2025 Rahim Alizada
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.jyvee.spring.webstorage.provider;

import com.jyvee.spring.test.webstorage.LocalStorageProvider;
import com.jyvee.spring.webstorage.configuration.LocalStorageConfigurationProperties;
import com.jyvee.spring.webstorage.configuration.LocalStorageConfigurationPropertiesImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LocalStorageProviderTest extends AbstractStorageProviderTest {

    private Path basePath;

    private LocalStorageProvider localProvider;

    @BeforeAll
    void beforeAll() throws IOException {
        this.basePath = Files.createTempDirectory("");

        final LocalStorageConfigurationProperties configurationProperties =
            new LocalStorageConfigurationPropertiesImpl(URI.create("https://site.url/base"), this.basePath);
        this.localProvider = new LocalStorageProvider(configurationProperties);
        setProvider(this.localProvider);
    }

    @Test
    void save_pathOutsideStorageFolder_throwsAndWritesNothing() {
        final String path = "temp-path/../../" + this.basePath.getFileName() + "_outside.txt";
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> this.localProvider.save(path, "text/plain", new byte[] {1}, Map.of()));
        Assertions.assertFalse(
            Files.exists(this.basePath.resolveSibling(this.basePath.getFileName() + "_outside.txt")));
    }

    @Test
    void allMethods_pathOutsideStorageFolder_throw() {
        final String outside = "../outside.txt";
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.localProvider.list(".."));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.localProvider.load(outside));
        Assertions.assertThrows(IllegalArgumentException.class, () -> this.localProvider.delete(outside));
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> this.localProvider.copy("temp-path/test.txt", outside));
        Assertions.assertThrows(IllegalArgumentException.class,
            () -> this.localProvider.move(outside, "temp-path/test.txt"));
    }

    @Test
    void save_dotDotSegmentInsideStorageFolder_savesNormalizedPath() throws IOException {
        this.localProvider.save("temp-path/sub/../test.txt", "text/plain", new byte[] {1}, Map.of());
        Assertions.assertEquals(List.of("temp_path/test.txt"), this.localProvider.list("temp-path"));
    }

}
