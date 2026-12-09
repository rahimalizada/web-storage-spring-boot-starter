# web-storage-spring-boot-starter

[![Maven Central](https://img.shields.io/maven-central/v/com.jyvee.spring/web-storage-spring-boot-starter)](https://central.sonatype.com/artifact/com.jyvee.spring/web-storage-spring-boot-starter)
[![License](https://img.shields.io/github/license/rahimalizada/web-storage-spring-boot-starter)](LICENSE)

A Spring Boot starter for storing uploaded files on a local disk or in S3-compatible storage (AWS S3,
DigitalOcean Spaces, MinIO and others). It checks each file's content type, size and image dimensions before
saving, and returns a public URL for it. It talks to S3 over plain HTTP, with no AWS SDK.

```java
@PostMapping("/avatars")
public List<StoredFile> upload(@RequestParam List<MultipartFile> files) throws IOException {
  return storage.save(MyFileType.AVATAR, files);
}
```

## Quick start

Prerequisites: Java 25 and Spring Boot 4 with Spring MVC.

1. Add the dependency. The latest version is on the Maven Central badge above.

   ```xml
   <dependency>
     <groupId>com.jyvee.spring</groupId>
     <artifactId>web-storage-spring-boot-starter</artifactId>
     <version>1.0.33</version>
   </dependency>
   ```

2. Configure one storage in `application.properties`, local or S3 (see [Configuration](#configuration)):

   ```properties
   web-storage.local.path=/var/www/uploads
   web-storage.local.endpoint=https://files.example.com
   ```

3. Write the class your app keeps for a stored file. Any class works; here a record:

   ```java
   public record StoredFile(URI uri, String storageId, String path, String contentType, long size,
                            String checksum, Map<String, String> metadata, Instant timestamp) {}
   ```

4. Declare your file types. Each one names its folder and, through the validator interfaces it implements,
   its checks. A limit left `null` is not checked.

   ```java
   @Getter
   public enum MyFileType implements FileType, StorageContentTypeValidatorConfiguration,
       StorageSizeValidatorConfiguration, StorageImageValidatorConfiguration {

     AVATAR("avatars", Set.of("image/jpeg", "image/png"), 1024L, 2 * 1024 * 1024L, 100, 100, 2000, 2000);

     private final Path path;
     private final Set<String> contentTypes;
     private final Long minSize;
     private final Long maxSize;
     private final Integer minWidth;
     private final Integer minHeight;
     private final Integer maxWidth;
     private final Integer maxHeight;

     MyFileType(String path, Set<String> contentTypes, Long minSize, Long maxSize,
                Integer minWidth, Integer minHeight, Integer maxWidth, Integer maxHeight) {
       this.path = Path.of(path);
       this.contentTypes = contentTypes;
       this.minSize = minSize;
       this.maxSize = maxSize;
       this.minWidth = minWidth;
       this.minHeight = minHeight;
       this.maxWidth = maxWidth;
       this.maxHeight = maxHeight;
     }
   }
   ```

5. Add a repository for your storage: extend `AbstractLocalStorageRepository` or
   `AbstractS3StorageRepository` and say how to build your file class.

   ```java
   @Component
   public class FileStorage extends AbstractLocalStorageRepository<StoredFile> {

     @Override
     public StoredFile newInstance(URI uri, String storageId, String path, String contentType, long size,
                                   String checksum, Map<String, String> metadata, Instant timestamp) {
       return new StoredFile(uri, storageId, path, contentType, size, checksum, metadata, timestamp);
     }
   }
   ```

6. Inject it and save the uploads, as in the example at the top.

## Usage

The repository saves, reads and manages files:

| Method                                          | What it does                                               |
| ----------------------------------------------- | ---------------------------------------------------------- |
| `save(fileType, multipartFiles)`                | Checks and saves uploaded files; returns one per file.     |
| `save(fileType, path, contentType, bytes, map)` | Checks and saves one file from bytes, with extra metadata. |
| `load(path)`                                    | Reads a stored file's details and metadata.                |
| `list(path)`                                    | Lists the stored paths under a folder.                     |
| `copy(from, to)`, `move(from, to)`              | Copies or moves a stored file.                             |
| `delete(path)`, `delete(paths)`                 | Deletes stored files.                                      |

- **Checks.** A file that fails a check throws `IllegalArgumentException` and is not saved. The image check
  also stores the image's `width` and `height` in the file's metadata.
- **Metadata.** Every saved file keeps its original `filename` and its `fileType` name, plus what the checks
  add.
- **Where files go.** A file is stored at `<file type path>/<a>/<b>/<md5>/<file name>`, where `<md5>` is the
  MD5 checksum of its content and `<a>` and `<b>` are its first two characters; the same content saved under
  the same name lands on the same path. To choose your own layout, declare a `StoragePathProvider` bean.
- **Your own checks.** Declare a `StorageValidator` bean; it runs with the built-in ones on every save.

## Configuration

Set one of the two storages. Keep secrets out of committed files: pass the S3 URI as the environment
variable `WEB_STORAGE_S3_URI`.

### Local disk

| Property                     | What it is                                                           |
| ---------------------------- | -------------------------------------------------------------------- |
| `web-storage.local.path`     | Folder the files are written to.                                     |
| `web-storage.local.endpoint` | Public base URL those files are served from (by your web server).    |

The file system must support user-defined file attributes: the content type, checksum and metadata are kept
there. On Linux, new files and folders get the owner `www-data` and mode `rwxr-xr-x` when the process may set
them.

### S3-compatible storage

One property, `web-storage.s3.uri`, holds the whole connection:

```text
https://<service host>/?region=<region>&bucket=<bucket>&key=<access key>&secret=<secret key>&endpoint=<public base URL>
```

For example, DigitalOcean Spaces:

```text
https://fra1.digitaloceanspaces.com/?region=fra1&bucket=my-bucket&key=...&secret=...&endpoint=https://my-bucket.fra1.cdn.digitaloceanspaces.com
```

URL-encode any value with special characters.

## Building

The tests start an S3 mock in a container, so Docker must be running.

```sh
mvn verify
```

## Contributing

Issues and pull requests are welcome: see [CONTRIBUTING.md](CONTRIBUTING.md). Report a security
vulnerability privately, as [SECURITY.md](SECURITY.md) says.

## License

[Apache License 2.0](LICENSE).
