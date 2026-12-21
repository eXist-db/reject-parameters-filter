# eXist-db REST parameter filter

A tiny, zero-dependency servlet filter that answers **400 Bad Request** to any
request carrying one of the eXist-db REST parameters — by default `_query`,
`_xpath`, `_xsl` and `_source` — in the query string or a web form body.

It is a mitigation for installations that **cannot upgrade to eXist-db 6.4.2
yet**. On 6.4.2 and later these parameters are controlled by configuration and
you do not need this filter.

## What it does and does not do

- **Does:** reject the listed parameters on every path the filter is mapped to,
  including the paths of your applications, before eXist-db sees them.
- **Does not:** close the REST server itself. For that, see *"Close the REST
  server for direct requests"* in the documentation article named below.
- **Does not:** re-check requests that a controller forwards internally.

For the full picture, see the documentation article *"Security Defaults since
eXist-db 6.4.2"*.

## Compatibility

Tested with the same compiled class on eXist-db **4.11.2, 5.5.2 and 6.4.1**.
Built for Java 8 (class file version 52.0).

## Install

### From the release jar

1. Download `reject-parameters-filter-<version>.jar` from the
   [GitHub release](https://github.com/eXist-db/reject-parameters-filter/releases).
2. Copy it into the eXist-db web application's library folder:
   - eXist-db 5.x / 6.x: `etc/webapp/WEB-INF/lib/`
   - eXist-db 4.x: `webapp/WEB-INF/lib/`
3. Register the filter in the same `web.xml` (see below).
4. Restart eXist-db.

### From Maven

```xml
<dependency>
    <groupId>org.exist-db</groupId>
    <artifactId>reject-parameters-filter</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Configure `web.xml`

Add the filter and map it to everything. Put the mapping **before** the
servlet mappings in the file.

```xml
<filter>
    <filter-name>RejectParameters</filter-name>
    <filter-class>org.exist.rejectparameters.RejectParametersFilter</filter-class>
    <!-- optional; this is the default -->
    <init-param>
        <param-name>parameters</param-name>
        <param-value>_query, _xpath, _xsl, _source</param-value>
    </init-param>
</filter>
<filter-mapping>
    <filter-name>RejectParameters</filter-name>
    <url-pattern>/*</url-pattern>
</filter-mapping>
```

The filter's default dispatcher is `REQUEST`, so requests that a controller
forwards internally are not filtered again — which is what you want.

Mapping it to `/*` also rejects these parameters on `/exist/rest`. If you
genuinely use the REST API with these parameters, map the filter to your
application paths only instead of `/*`.

## Build

Requires a Java 8 JDK and Maven.

```sh
mvn clean package
# -> target/reject-parameters-filter-<version>.jar
```

## Release

```sh
mvn -Prelease deploy
```

Needs a GPG signing key and a Sonatype Central user token in
`~/.m2/settings.xml` (server id `central`). The deployment is reviewed and
released by hand in the Central Portal, then the jar is attached to a GitHub
release.

## License

GNU Lesser General Public License, version 2.1 or later. See `LICENSE`.
