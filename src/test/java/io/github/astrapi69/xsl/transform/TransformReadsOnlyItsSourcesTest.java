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
package io.github.astrapi69.xsl.transform;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.expectThrows;

import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.transform.TransformerException;
import javax.xml.transform.stream.StreamSource;

import org.testng.annotations.Test;

/**
 * {@link XsltTransformerExtensions} reads nothing but the given xml and the given stylesheet
 */
public class TransformReadsOnlyItsSourcesTest
{

	private static final String STYLESHEET = "<xsl:stylesheet version=\"1.0\""
		+ " xmlns:xsl=\"http://www.w3.org/1999/XSL/Transform\"><xsl:output method=\"text\"/>"
		+ "<xsl:template match=\"/\">%s<xsl:value-of select=\"/a\"/></xsl:template></xsl:stylesheet>";

	private static String outside() throws Exception
	{
		Path file = Files.createTempFile("outside", ".txt");
		file.toFile().deleteOnExit();
		return "<!DOCTYPE a [<!ENTITY outside SYSTEM \""
			+ Files.writeString(file, "outside").toUri() + "\">]>";
	}

	private static String transform(final String xml, final String xslt) throws Exception
	{
		ByteArrayOutputStream result = new ByteArrayOutputStream();
		XsltTransformerExtensions.transform(new StreamSource(new StringReader(xml)),
			new StreamSource(new StringReader(xslt)), result);
		return result.toString(StandardCharsets.UTF_8);
	}

	@Test
	public void anXmlThatRefersToAFileIsRefused() throws Exception
	{
		String xml = outside() + "<a>&outside;</a>";
		expectThrows(TransformerException.class, () -> transform(xml, STYLESHEET.formatted("")));
	}

	@Test
	public void aStylesheetThatRefersToAFileIsRefused() throws Exception
	{
		String xslt = outside() + STYLESHEET.formatted("&outside;");
		expectThrows(TransformerException.class, () -> transform("<a>text</a>", xslt));
	}

	@Test
	public void anEntityOfTheXmlItselfIsTransformed() throws Exception
	{
		assertEquals(transform("<!DOCTYPE a [<!ENTITY inside \"text\">]><a>&inside;</a>",
			STYLESHEET.formatted("")), "text");
	}

}
