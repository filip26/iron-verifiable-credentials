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
import com.apicatalog.web.media.MediaType;
import com.fasterxml.jackson.core.JsonParseException;

public final class ContextLoader implements DocumentLoader {

    private static final Map<String, Document> CONTEXTS = Map.of(
            SecurityContexts.VCDM_V1,
            context(SecurityContexts.VCDM_V1),

            SecurityContexts.VCDM_V2,
            context(SecurityContexts.VCDM_V2),

            SecurityContexts.ED25519_2020_V1,
            context(SecurityContexts.ED25519_2020_V1),

            SecurityContexts.VCDI_V2,
            context(SecurityContexts.VCDI_V2),

            "https://www.w3.org/ns/credentials/examples/v2",
            resource("https://www.w3.org/ns/credentials/examples/v2", "examples-v2.json"),

            "https://w3id.org/citizenship/v4rc1",
            resource("https://w3id.org/citizenship/v4rc1", "citizenship-v4rc1.json"));

    private static final ContextLoader DEFAULT = new ContextLoader();

    private ContextLoader() {
        // static class
    }

    public static DocumentLoader instance() {
        return DEFAULT;
    }

    @Override
    public Document loadDocument(URI url, Options options) throws LoaderException {
        return CONTEXTS.get(url.toString());
    }

    private static Document resource(String uri, String name) {
        return document(URI.create(uri), Resources.class.getResourceAsStream("context/" + name));
    }

    private static Document context(String uri) {
        return document(URI.create(uri), SecurityContexts.contextAsStream(uri));
    }

    private static Document document(URI uri, InputStream is) {
        try (var parser = Jackson2Parser.newParser(is, Resources.JACKSON_FACTORY)) {

            return new Document(uri, Tree.read(parser), MediaType.JSON_LD, null, null); // TODO set context profile

        } catch (JsonParseException e) {
            throw new IllegalStateException(e);

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
