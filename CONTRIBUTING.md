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

Maintainers only. Releases come from a release pull request that
[release-please](https://github.com/googleapis/release-please) keeps open.
After each merge to `main` it works out the next version from the pull request
titles (`fix` or `chore` a patch, `feat` a minor, `feat!` or a `BREAKING CHANGE:` footer a
major) and adds those changes to [CHANGELOG.md](CHANGELOG.md). `chore` is for dependency
updates and is listed under Dependencies; repository work (`ci`, `build`, `docs`,
`test`, `refactor`) stays out of the release notes.

To release, merge the release pull request. The `Release` workflow then tags
the commit, publishes that version to Maven Central from the `release`
environment (which alone may use the signing key and the Maven Central login),
attaches the jars to the GitHub release and publishes it.

The version in `pom.xml` stays `1.0.0-SNAPSHOT`: the workflow sets the real
one. A published version cannot be changed on Maven Central or GitHub: fix a
broken one with a new version.
