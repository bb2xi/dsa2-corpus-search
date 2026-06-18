package xml;

import model.SearchResult;
import model.Token;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.io.File;
import java.util.List;

public class XMLExporter {

    public void export(List<SearchResult> results, String filePath) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("searchResults");
            root.setAttribute("totalResults", String.valueOf(results.size()));
            doc.appendChild(root);

            for (SearchResult result : results) {
                Element resultEl = doc.createElement("result");
                resultEl.setAttribute("index", String.valueOf(result.resultIndex));

                Element sentenceEl = doc.createElement("sentence");
                sentenceEl.setAttribute("index", String.valueOf(result.sentence.index));

                // Left context
                Element leftEl = doc.createElement("leftContext");
                for (Token t : result.leftContext) {
                    leftEl.appendChild(buildTokenElement(doc, t, false));
                }
                sentenceEl.appendChild(leftEl);

                // Matched token
                Element matchEl = doc.createElement("match");
                matchEl.appendChild(buildTokenElement(doc, result.sentence.tokens.get(result.tokenIndex), true));
                sentenceEl.appendChild(matchEl);

                // Right context
                Element rightEl = doc.createElement("rightContext");
                for (Token t : result.rightContext) {
                    rightEl.appendChild(buildTokenElement(doc, t, false));
                }
                sentenceEl.appendChild(rightEl);

                resultEl.appendChild(sentenceEl);
                root.appendChild(resultEl);
            }

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformer.transform(new DOMSource(doc), new StreamResult(new File(filePath)));

            System.out.println("Exported " + results.size() + " results to " + filePath);
        } catch (Exception e) {
            System.err.println("XML export failed: " + e.getMessage());
        }
    }

    private Element buildTokenElement(Document doc, Token token, boolean matched) {
        Element el = doc.createElement("token");
        el.setAttribute("word", token.word);
        el.setAttribute("lemma", token.lemma);
        el.setAttribute("pos", token.pos);
        if (matched) {
            el.setAttribute("matched", "true");
        }
        return el;
    }
}
