/**
 * The MIT License
 *
 * Copyright (C) 2015 Asterios Raptis
 *
 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the
 * "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish,
 * distribute, sublicense, and/or sell copies of the Software, and to
 * permit persons to whom the Software is furnished to do so, subject to
 * the following conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package io.github.astrapi69.xml;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.commons.io.FileUtils;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import io.github.astrapi69.lang.ClassExtensions;
import io.github.astrapi69.xml.transform.TransformerFactoryInitializer;

/**
 * The class {@link XmlExtensions}
 */
public final class XmlExtensions
{

	private XmlExtensions()
	{
	}

	/**
	 * Gets the input source from the given xml string.
	 *
	 * @param xmlString
	 *            the xml as string object
	 * @return the input source
	 */
	public static InputSource getInputSource(final String xmlString)
	{
		return new InputSource(new StringReader(xmlString));
	}

	/**
	 * Load from the given file name that should represent an xml file and transform it to the
	 * generic type object. Only XStream's own standard types are built, the types of an application
	 * are given to {@link #loadXStreamObject(File, Class...)}
	 *
	 * @param <T>
	 *            the generic type
	 * @param xmlFile
	 *            the xml file
	 * @return the object from the given xml file.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	public static <T> T loadObject(final File xmlFile) throws IOException
	{
		try (InputStream is = FileUtils.openInputStream(xmlFile))
		{
			return loadXStreamObject(is);
		}
	}

	/**
	 * Load from the given file name that should represent an xml file and transform it to the
	 * generic type object.
	 *
	 * @param <T>
	 *            the generic type
	 * @param xmlFile
	 *            the xml file
	 * @param clazz
	 *            the class of the generic type
	 * @return the object from the given xml file.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	public static <T> T loadObject(final File xmlFile, final Class<T> clazz) throws IOException
	{
		Objects.requireNonNull(clazz);
		try (InputStream is = FileUtils.openInputStream(xmlFile))
		{
			return loadObject(is, clazz);
		}
	}

	/**
	 * Formats the given unformatted xml {@link String} object with default indent of 4
	 *
	 * @param xmlString
	 *            the given unformatted xml {@link String} object
	 * @return the generated formatted xml {@link String} object
	 * @throws ParserConfigurationException
	 *             the parser configuration exception
	 * @throws SAXException
	 *             is thrown if a sax parse error occurs
	 * @throws IOException
	 *             Signals that an I/O exception has occurred
	 * @throws TransformerException
	 *             is thrown if an error occurred with during the transformation process
	 */
	public static String prettyPrint(String xmlString)
		throws ParserConfigurationException, IOException, SAXException, TransformerException
	{
		return prettyPrint(xmlString, 4);
	}

	/**
	 * Formats the given unformatted xml {@link String} object with the given indent
	 *
	 * @param xmlString
	 *            the given unformatted xml {@link String} object
	 * @param indent
	 *            the number for indent the xml {@link String} object
	 * @return the generated formatted xml {@link String} object
	 * @throws ParserConfigurationException
	 *             the parser configuration exception
	 * @throws SAXException
	 *             is thrown if a sax parse error occurs
	 * @throws IOException
	 *             Signals that an I/O exception has occurred
	 * @throws TransformerException
	 *             is thrown if an error occurred with during the transformation process
	 */
	public static String prettyPrint(final String xmlString, int indent)
		throws ParserConfigurationException, IOException, SAXException, TransformerException
	{
		// not DocumentExtensions.toString of xml-base: since 2 it leaves out the xml declaration
		final Transformer transformer = TransformerFactoryInitializer
			.newTransformer(Map.of("indent-number", indent, XMLConstants.ACCESS_EXTERNAL_DTD, "",
				XMLConstants.ACCESS_EXTERNAL_STYLESHEET, ""), Map.of(OutputKeys.INDENT, "yes"));
		final StringWriter writer = new StringWriter();
		transformer.transform(new DOMSource(newDocument(xmlString)), new StreamResult(writer));
		return writer.toString();
	}

	/**
	 * Parses the given xml by itself: an external DTD is not loaded, and a reference to anything
	 * else outside of the xml ends with a {@link SAXException}. The parser is the one of the JDK,
	 * since another one on the class path may not know these settings
	 */
	private static Document newDocument(final String xmlString)
		throws ParserConfigurationException, IOException, SAXException
	{
		final DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultNSInstance();
		factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
		return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xmlString)));
	}

	/**
	 * Load from the given input stream that should represent an xml file and transform it to the
	 * generic type object.
	 *
	 * @param <T>
	 *            the generic type
	 * @param is
	 *            the input stream
	 * @param clazz
	 *            the clazz of the generic type
	 * @return the object from the given input stream.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	private static <T> T loadObject(final InputStream is, final Class<T> clazz) throws IOException
	{
		Objects.requireNonNull(is);
		Objects.requireNonNull(clazz);
		final String xmlString = new String(is.readAllBytes(), StandardCharsets.UTF_8);
		return io.github.astrapi69.xml.jackson.XmlToObjectExtensions.toObject(xmlString, clazz);
	}

	/**
	 * Load from the given file name that should represent an xml file and transform it to the
	 * generic type object. Only XStream's own standard types are built, the types of an application
	 * are given to {@link #loadXStreamObject(String, Class...)}
	 *
	 * @param <T>
	 *            the generic type
	 * @param xmlFileName
	 *            the xml file name
	 * @return the object from the given xml file.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	public static <T> T loadObject(final String xmlFileName) throws IOException
	{
		try (InputStream is = ClassExtensions.getResourceAsStream(xmlFileName))
		{
			return loadXStreamObject(is);
		}
	}

	/**
	 * Load from the given file name that should represent an xml file and transform it to the
	 * generic type object.
	 *
	 * @param <T>
	 *            the generic type
	 * @param xmlFileName
	 *            the xml file name
	 * @param clazz
	 *            the class of the generic type
	 * @return the object from the given xml file.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	public static <T> T loadObject(final String xmlFileName, final Class<T> clazz)
		throws IOException
	{
		Objects.requireNonNull(clazz);
		try (InputStream is = ClassExtensions.getResourceAsStream(xmlFileName))
		{
			return loadObject(is, clazz);
		}
	}

	/**
	 * Loads the object of the given xml file with XStream. The xml may name the given types and
	 * XStream's own standard types; any other type it names ends the read
	 *
	 * @param <T>
	 *            the generic type
	 * @param xmlFile
	 *            the xml file
	 * @param allowedTypes
	 *            the types that may be built besides XStream's own standard types
	 * @return the object from the given xml file
	 * @throws IOException
	 *             Signals that an I/O exception has occurred
	 */
	public static <T> T loadXStreamObject(final File xmlFile, final Class<?>... allowedTypes)
		throws IOException
	{
		try (InputStream is = FileUtils.openInputStream(xmlFile))
		{
			return loadXStreamObject(is, allowedTypes);
		}
	}

	/**
	 * Loads the object of the given xml resource on the class path with XStream. The xml may name
	 * the given types and XStream's own standard types; any other type it names ends the read
	 *
	 * @param <T>
	 *            the generic type
	 * @param xmlFileName
	 *            the name of the xml resource
	 * @param allowedTypes
	 *            the types that may be built besides XStream's own standard types
	 * @return the object from the given xml resource
	 * @throws IOException
	 *             Signals that an I/O exception has occurred
	 */
	public static <T> T loadXStreamObject(final String xmlFileName, final Class<?>... allowedTypes)
		throws IOException
	{
		try (InputStream is = ClassExtensions.getResourceAsStream(xmlFileName))
		{
			return loadXStreamObject(is, allowedTypes);
		}
	}

	private static <T> T loadXStreamObject(final InputStream is, final Class<?>... allowedTypes)
		throws IOException
	{
		return io.github.astrapi69.xstream.XmlToObjectExtensions
			.toObject(new String(is.readAllBytes(), StandardCharsets.UTF_8), allowedTypes);
	}

	/**
	 * Creates a tag from the given string values. Can be used for creating html or xml tags.
	 *
	 * @param tagname
	 *            the tag name
	 * @param value
	 *            the value from the tag
	 * @param attributes
	 *            a map with the attributes
	 * @return the string
	 */
	public static String newTag(final String tagname, final String value,
		final Map<String, String> attributes)
	{
		final StringBuilder xmlTag = new StringBuilder();
		xmlTag.append("<").append(tagname);
		if (attributes != null && !attributes.isEmpty())
		{
			xmlTag.append(" ");
			int count = 1;
			for (final Map.Entry<String, String> attributte : attributes.entrySet())
			{
				xmlTag.append(attributte.getKey());
				xmlTag.append("=");
				xmlTag.append("\"").append(attributte.getValue()).append("\"");
				if (count != attributes.size())
				{
					xmlTag.append(" ");
				}
				count++;
			}
		}
		xmlTag.append(">");
		xmlTag.append(value);
		xmlTag.append("</").append(tagname).append(">");
		return xmlTag.toString();
	}

}
