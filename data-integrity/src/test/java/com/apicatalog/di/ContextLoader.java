package com.apicatalog.di;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.util.Map;

import com.apicatalog.jsonld.Document;
import com.apicatalog.jsonld.loader.DocumentLoader;
import com.apicatalog.jsonld.loader.LoaderException;
import com.apicatalog.security.vocab.SecurityContexts;
import com.apicatalog.tree.io.Tree;
import com.apicatalog.tree.io.jakcson.Jackson2Parser;
import com.fasterxml.jackson.core.JsonParseException;

public class ContextLoader implements DocumentLoader {

    static final Map<String, Document> CONTEXTS = Map.of(
            SecurityContexts.VCDM_V1,
            context(SecurityContexts.VCDM_V1),

            SecurityContexts.VCDM_V2,
            context(SecurityContexts.VCDM_V2),

            SecurityContexts.ED25519_2020_V1,
            context(SecurityContexts.ED25519_2020_V1),

            SecurityContexts.VCDI_V2,
            context(SecurityContexts.VCDI_V2),

            "https://www.w3.org/ns/credentials/examples/v2",
            resource("examples-v2.json"),

            "https://w3id.org/citizenship/v4rc1",
            resource("citizenship-v4rc1.json"));

    @Override
    public Document loadDocument(URI url, Options options) throws LoaderException {
        return CONTEXTS.get(url.toString());
    }

    public static DocumentLoader getInstance() {
        return new ContextLoader();
    }

    static Document resource(String name) {
        return document(Resources.class.getResourceAsStream("context/" + name));
    }

    static Document context(String name) {
        return document(SecurityContexts.contextAsStream(name));
    }

    static Document document(InputStream is) {
        try (var parser = Jackson2Parser.newParser(is, Resources.JACKSON_FACTORY)) {

            return new Document(null, Tree.read(parser), null, null, null);

        } catch (JsonParseException e) {
            throw new IllegalStateException(e);

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

    }
}
