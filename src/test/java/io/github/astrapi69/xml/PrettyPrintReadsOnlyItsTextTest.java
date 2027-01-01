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

import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.annotations.Test;
import org.xml.sax.SAXException;

/**
 * {@link XmlExtensions#prettyPrint(String)} reads nothing but the given text
 */
public class PrettyPrintReadsOnlyItsTextTest
{

	private static Path file(final String content) throws Exception
	{
		Path file = Files.createTempFile("outside", ".txt");
		file.toFile().deleteOnExit();
		return Files.writeString(file, content);
	}

	@Test
	public void aReferenceToAFileIsRefused() throws Exception
	{
		String xml = "<!DOCTYPE a [<!ENTITY outside SYSTEM \"" + file("outside").toUri()
			+ "\">]><a>&outside;</a>";
		expectThrows(SAXException.class, () -> XmlExtensions.prettyPrint(xml));
	}

	@Test
	public void aParameterEntityFromAFileIsRefused() throws Exception
	{
		String xml = "<!DOCTYPE a [<!ENTITY % outside SYSTEM \""
			+ file("<!ENTITY text 'outside'>").toUri() + "\"> %outside;]><a>&text;</a>";
		expectThrows(SAXException.class, () -> XmlExtensions.prettyPrint(xml));
	}

	@Test
	public void aDoctypeWithADtdElsewhereIsPrintedWithoutLoadingIt() throws Exception
	{
		String xml = "<!DOCTYPE a SYSTEM \"" + Path.of("no-such-directory", "a.dtd").toUri()
			+ "\"><a><b>text</b></a>";
		assertTrue(XmlExtensions.prettyPrint(xml).contains("<b>text</b>"));
	}

	@Test
	public void anEntityOfTheTextItselfIsPrinted() throws Exception
	{
		String xml = "<!DOCTYPE a [<!ENTITY inside \"text\">]><a>&inside;</a>";
		assertTrue(XmlExtensions.prettyPrint(xml).contains("text"));
	}

}
