# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project adheres
to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2026-12-21

### Added
- `RejectParametersFilter`: a servlet filter that answers 400 to requests
  carrying any of the eXist-db REST parameters (`_query`, `_xpath`, `_xsl`,
  `_source` by default) in the query string or a web form body.
- Configurable parameter list via the `parameters` init-param.
- Verified on eXist-db 4.11.2, 5.5.2 and 6.4.1; built for Java 8.
