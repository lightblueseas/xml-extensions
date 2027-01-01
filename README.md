# Overview

<div style="text-align: center">

[![Java CI with Gradle](https://github.com/lightblueseas/xml-extensions/actions/workflows/gradle.yml/badge.svg)](https://github.com/lightblueseas/xml-extensions/actions/workflows/gradle.yml)
[![Coverage Status](https://codecov.io/gh/lightblueseas/xml-extensions/branch/develop/graph/badge.svg)](https://codecov.io/gh/lightblueseas/xml-extensions)
[![Open Issues](https://img.shields.io/github/issues/lightblueseas/xml-extensions.svg?style=flat)](https://github.com/lightblueseas/xml-extensions/issues)
[![Maven Central](https://maven-badges.herokuapp.com/maven-central/io.github.astrapi69/xml-extensions/badge.svg)](https://maven-badges.herokuapp.com/maven-central/io.github.astrapi69/xml-extensions)
[![Javadocs](http://www.javadoc.io/badge/io.github.astrapi69/xml-extensions.svg)](http://www.javadoc.io/doc/io.github.astrapi69/xml-extensions)
[![MIT license](http://img.shields.io/badge/license-MIT-brightgreen.svg?style=flat)](http://opensource.org/licenses/MIT)
[![Donate](https://img.shields.io/badge/donate-❤-ff2244.svg)](https://www.paypal.com/cgi-bin/webscr?cmd=_s-xclick&hosted_button_id=GVBTWLRAZ7HB8)
[![Hits Of Code](https://hitsofcode.com/github/lightblueseas/xml-extensions?branch=develop)](https://hitsofcode.com/github/lightblueseas/xml-extensions/view?branch=develop)

</div>

Useful extensions methods and utilities for handle xml or transform xslt

> Please support this project by simply putting a Github <!-- Place this tag where you want the button to render. -->
<a class="github-button" href="https://github.com/lightblueseas/xml-extensions" data-icon="octicon-star" aria-label="Star lightblueseas/xml-extensions on GitHub">Star ⭐</a>
>
> Share this library with friends on Twitter and everywhere else you can
>
> If you love this project [![donation](https://img.shields.io/badge/donate-❤-ff2244.svg)](https://www.paypal.com/cgi-bin/webscr?cmd=_s-xclick&hosted_button_id=GVBTWLRAZ7HB8)

## gradle dependency

You can first define the version in the ext section and add than the following gradle dependency to
your project `build.gradle` if you want to import the core functionality of xml-extensions:

define version in file gradle.properties

```
xmlExtensionsVersion=9.1
```

or in build.gradle ext area

```
    xmlExtensionsVersion = "9.1"
```

then add the dependency to the dependencies area

```
    implementation("io.github.astrapi69:xml-extensions:$xmlExtensionsVersion")
```

## Maven dependency

Maven dependency is now on sonatype.
Check out [sonatype repository](https://oss.sonatype.org/index.html#nexus-search;gav~io.github.astrapi69~xml-extensions~~~) for latest snapshots and releases.

Add the following maven dependency to your project `pom.xml` if you want to import the core functionality of xml-extensions:

Than you can add the dependency to your dependencies:

    <properties>
            ...
        <!-- XML-EXTENSIONS version -->
        <xml-extensions.version>9.1</xml-extensions.version>
            ...
    </properties>
            ...
        <dependencies>
            ...
            <!-- XML-EXTENSIONS DEPENDENCY -->
            <dependency>
                <groupId>io.github.astrapi69</groupId>
                <artifactId>xml-extensions</artifactId>
                <version>${xml-extensions.version}</version>
            </dependency>
            ...
        </dependencies>

## Reading with XStream: name the types

Since 9.0 whoever reads an xml with XStream names the types it may hold. The standard types of XStream need no name: texts,
numbers, dates, lists and maps, and whatever is an enum, an array, a collection, a map, a number or a throwable, your own
included.

```java
Employee employee = XmlExtensions.loadXStreamObject(xmlFile, Employee.class);
String jackson = XmlFrameworkConverter.xstreamToJackson(xml, Employee.class);
String jaxb = XmlFrameworkConverter.xstreamToJaxb(xml, Club.class, Person.class);
BiMap<Character, ObfuscationOperationRule<Character, Character>> rules = XmlDecryptionExtensions
    .readFromFileAsXmlAndHex(file, aliases, ObfuscationOperationRule.class);
```

- A type is named when the xml names it: the root, the entries of a list or a map, and a `class` attribute. The type of a
  field that is declared as exactly this type needs no name.
- Any other type that is not named ends the read with a `ForbiddenClassException`, whose message is the name of the type.
  Inside a type that reads itself with `readObject`, as `HashBiMap` does, that exception is the cause of a
  `ConversionException`.
- An alias is a name for a type and allows no type.
- `readFromFileAsXmlAndHex` with wildcards builds the types the wildcards name, and with an `XStream` the types its caller
  allowed on it.
- `XmlExtensions.loadObject(file, Employee.class)` reads with Jackson, as before.

Which types need a name is in the README of
[xstream-extensions](https://github.com/astrapi69/xstream-extensions#reading-name-the-types).

## External DTDs and entities

`XmlExtensions.prettyPrint` since 9.0 and `XsltTransformerExtensions.transform` since 9.1 load no external DTD and no external
entity.

- An external entity ends the call with an exception, a `SAXException` or a `TransformerException`.
- `prettyPrint` does not load an external DTD and prints the xml without it; `transform` ends with a `TransformerException`.
- What a stylesheet loads itself, with `xsl:include`, `xsl:import` or `document()`, is loaded as before.
- Whoever needs external parts creates the parser or the `Transformer` with the JDK and allows them there.

## Running on JDK 25

xml-extensions 9.0 needs JDK 25 or later; 8.2 ran on JDK 11 and later.

XStream reads and writes a type it has no converter for by reflection, and since version 16 the JDK refuses that for its
own classes, for instance for `Collections.emptyList()` or `List.of(...)`. Which types that concerns, and what an
application can do, is in the README of
[xstream-extensions](https://github.com/astrapi69/xstream-extensions#running-on-jdk-25). This library's own tests run with

```
--add-opens java.base/java.util=ALL-UNNAMED
```

## Note

No animals were harmed in the making of this library.

# Donations

This project is kept as an open source product and relies on contributions to remain being
developed. If you like this library, please consider a donation

over paypal: <br><br>
<a href="https://www.paypal.com/cgi-bin/webscr?cmd=_s-xclick&hosted_button_id=MJ7V43GU2H386" target="_blank">
<img src="https://www.paypalobjects.com/en_US/GB/i/btn/btn_donateCC_LG.gif" alt="PayPal this" title="PayPal – The safer, easier way to pay online!" style="border: none" />
</a>
<br><br>
or over bitcoin(BTC) with this address:

bc1ql2y99q7e8psndhcc3gferk03esw3qqf677rhjy

<img
src="https://github.com/astrapi69/jgeohash/blob/master/src/main/resources/img/bc1ql2y99q7e8psndhcc3gferk03esw3qqf677rhjy.png"
alt="Donation Bitcoin Wallet" width="250"/>

or over FIO with this address:

FIO7tFMUVAA9cHiPPqKMfMXiSxHrbpiFyRYqTketNuM67aULuwjop

<img
src="https://github.com/astrapi69/jgeohash/blob/master/src/main/resources/img/FIO7tFMUVAA9cHiPPqKMfMXiSxHrbpiFyRYqTketNuM67aULuwjop.png"
alt="Donation FIO Wallet" width="250"/>

or over Ethereum(ETH) with:

0xc057D159D3C8f3311E73568b334FF6fE82EB2b7D

<img
src="https://github.com/astrapi69/jgeohash/blob/master/src/main/resources/img/0xc057D159D3C8f3311E73568b334FF6fE82EB2b7D.png"
alt="Donation Ethereum Wallet" width="250"/>

or over Ethereum Classic(ETC) with:

0xF708cA86D86C246B69c3F4BAe431eBbe0c2bfddD

<img
src="https://github.com/astrapi69/jgeohash/blob/master/src/main/resources/img/0xF708cA86D86C246B69c3F4BAe431eBbe0c2bfddD.png"
alt="Donation Ethereum Classic Wallet" width="250"/>

or over Dogecoin(DOGE) with:

D5yi4Um8cpakd6yPRm2hGWuQ5nrVzhSSW1

<img
src="https://github.com/astrapi69/jgeohash/blob/master/src/main/resources/img/D5yi4Um8cpakd6yPRm2hGWuQ5nrVzhSSW1.png"
alt="Donation Dogecoin Wallet" width="250"/>

or over Monero(XMR) with:

49bqeRQ7Bf49oJFVC72pqpe5hFbb62pfXDYPdLsadGGF81KZW2ZfrPZ8PbAVu5X2v1TYAspeczMya3cYQysNS4usRRPQHVw

<img
src="https://github.com/astrapi69/jgeohash/blob/master/src/main/resources/img/49bqeRQ7Bf49oJFVC72pqpe5hFbb62pfXDYPdLsadGGF81KZW2ZfrPZ8PbAVu5X2v1TYAspeczMya3cYQysNS4usRRPQHVw.png"
alt="Donation Monero Wallet" width="250"/>

or over flattr:

<a href="https://flattr.com/submit/auto?fid=r7vp62&url=https%3A%2F%2Fgithub.com%2Flightblueseas%2Fxml-extensions" target="_blank">
<img src="http://api.flattr.com/button/flattr-badge-large.png" alt="Flattr this" title="Flattr this" style="border: none" />
</a>

## License

The source code comes under the liberal MIT License, making xml-extensions great for all types of applications.

## Semantic Versioning

The versions of xml-extensions are maintained with the Semantic Versioning guidelines.

Release version numbers will be incremented in the following format:

`<major>.<minor>.<patch>`

For detailed information on versioning you can visit the [wiki page](https://github.com/lightblueseas/mvn-parent-projects/wiki/Semantic-Versioning).

## Want to Help and improve it? ###

The source code for xml-extensions are on GitHub. Please feel free to fork and send pull requests!

Create your own fork of [lightblueseas/xml-extensions/fork](https://github.com/lightblueseas/xml-extensions/fork)

To share your changes, [submit a pull request](https://github.com/lightblueseas/xml-extensions/pull/new/develop).

Don't forget to add new units tests on your changes.

## Contacting the Developers

Do not hesitate to contact the xml-extensions developers with your questions, concerns, comments, bug reports, or feature requests.
- Feature requests, questions and bug reports can be reported at the [issues page](https://github.com/lightblueseas/xml-extensions/issues).

## Credits

|**Nexus Sonatype repositories**|
|     :---:      |
|[![sonatype repository](https://img.shields.io/nexus/r/https/oss.sonatype.org/io.github.astrapi69/xml-extensions.svg?style=for-the-badge)](https://oss.sonatype.org/index.html#nexus-search;gav~io.github.astrapi69~xml-extensions~~~)|
|Special thanks to [sonatype repository](https://www.sonatype.com) for providing a free maven repository service for open source projects|
|     <img width=1000/>     |

|**codecov.io**|
|     :---:      |
|[![Coverage Status](https://codecov.io/gh/lightblueseas/xml-extensions/branch/develop/graph/badge.svg)](https://codecov.io/gh/lightblueseas/xml-extensions)|
|Special thanks to [codecov.io](https://codecov.io) for providing a free code coverage for open source projects|
|     <img width=1000/>     |

|**javadoc.io**|
|     :---:      |
|[![Javadocs](http://www.javadoc.io/badge/io.github.astrapi69/xml-extensions.svg)](http://www.javadoc.io/doc/io.github.astrapi69/xml-extensions)|
|Special thanks to [javadoc.io](http://www.javadoc.io) for providing a free javadoc documentation for open source projects|
|     <img width=1000/>     |
