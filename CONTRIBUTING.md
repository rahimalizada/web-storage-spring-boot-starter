# Contributing

Issues and pull requests are welcome. Before a bigger change, open a feature
request so we can agree on it first. The code rules are in
[AGENTS.md](AGENTS.md).

## Set up

You need Java 25 and Maven 3.9 or later. The tests start an S3 mock in a container, so Docker must be running.

```sh
mvn verify
```

## Change something

1. Branch from `main`.
2. Add or change tests with the code.
3. Open a pull request. Its title follows Conventional Commits, for example
   `fix(s3): keep the content type on copy` or
   `feat: add a minimum duration to log`.
4. CI must pass. The pull request is squash-merged: its title becomes the
   commit subject and its description the commit body.

## Releasing

Maintainers only. A pushed `vX.Y.Z` tag on `main` builds the starter, sets
that version, publishes it to Maven Central and creates a GitHub release. The
publishing job runs in the `release` environment, which alone may use the
signing key and the Maven Central login, and stops if the tag is not on `main`.

```sh
git tag vX.Y.Z
```

```sh
git push origin vX.Y.Z
```

The version in `pom.xml` stays `1.0.0-SNAPSHOT`: the release workflow sets
the real one from the tag. The release notes are generated from the merged
pull requests and grouped by their labels
([.github/release.yaml](.github/release.yaml)); they are the changelog. A
published version cannot be changed on Maven Central: fix a broken one with a
new version.
