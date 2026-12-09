# AGENTS.md

Guidance for AI coding agents and contributors working in this repository.
Read [README.md](README.md) first for what the starter does.

## The project

- Stores uploaded files on a local disk or in S3-compatible storage, checking content type, size and image dimensions first.
- The app extends [AbstractLocalStorageRepository](src/main/java/com/jyvee/spring/webstorage/AbstractLocalStorageRepository.java)
  or [AbstractS3StorageRepository](src/main/java/com/jyvee/spring/webstorage/AbstractS3StorageRepository.java);
  the storage work is in the default methods of the `provider` interfaces.
- S3 is reached over plain HTTP with signed requests (`provider/s3`), never
  through the AWS SDK: keep it that way.
- [DigitalOceanITTest](src/test/java/com/jyvee/spring/webstorage/DigitalOceanITTest.java)
  runs against a real bucket; it stays `@Disabled` in commits.
- Java 25, Spring Boot 4 (version in `spring-boot.version` in
  [pom.xml](pom.xml)), Lombok, JSpecify. Every package has a
  `package-info.java` with `@NullMarked`; a value that may be null is
  marked `@Nullable`.
- The auto-configuration is listed in
  `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`.
- Configuration properties keep a Javadoc line on each field: Spring's
  configuration processor turns it into the IDE hint.

## Rules

- It is a library: no new runtime dependency without a reason in the pull
  request. Users get every dependency it adds.
- Keep the public API (the annotations, interfaces, base classes and property
  names in the README) compatible; a change that breaks it is a
  `BREAKING CHANGE:` and needs a new major version.
- When a property, default or behaviour changes, update the README in the same
  pull request.
- Match the existing style: 4-space indent in Java, 2 in XML and YAML
  ([.editorconfig](.editorconfig)), `final` parameters and locals.

## Build and check

```sh
mvn verify
```

CI runs `mvn package` on every push to `main` and every pull request.

## Git and GitHub

- Commit messages and pull request titles follow Conventional Commits:
  `feat`, `fix`, `docs`, `test`, `refactor`, `perf`, `ci`, `build`, `chore`; the `PR title`
  workflow refuses any other pull request title. `chore` is only for dependency updates:
  each makes a patch release, listed under Dependencies in the release notes.
- Every change reaches `main` through a pull request from its own branch,
  squash-merged once CI passes.
- Dependabot opens the dependency updates daily ([.github/dependabot.yml](.github/dependabot.yml)):
  minor and patch ones come grouped and merge by themselves once the checks
  pass; each major comes alone, labelled `major`, for the owner to merge.

## Releasing

Follow "Releasing" in [CONTRIBUTING.md](CONTRIBUTING.md): merging the release
pull request that release-please keeps open publishes to Maven Central and
creates the GitHub release. Never edit the version in `pom.xml`, `CHANGELOG.md`
or `.release-please-manifest.json` by hand; the release pull request is the
owner's to merge.
