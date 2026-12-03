package com.apicatalog.di;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.apicatalog.di.proof.DataIntegrityProof;
import com.apicatalog.di.proof.Ed25519Signature2020;
import com.apicatalog.di.proof.c14n.StaticJCS;
import com.apicatalog.di.proof.c14n.StaticRDFC;
import com.apicatalog.di.suite.ECDSA2019;
import com.apicatalog.di.suite.EdDSA2022;
import com.apicatalog.di.suite.MLDSA2024;
import com.apicatalog.di.suite.SLHDSA2024;
import com.apicatalog.jcs.Jcs;
import com.apicatalog.jsonld.JsonLd;
import com.apicatalog.jsonld.JsonLdException;
import com.apicatalog.jsonld.Options;
import com.apicatalog.jsonld.loader.DocumentLoader;
import com.apicatalog.jsonld.loader.StaticLoader;
import com.apicatalog.rdf.canon.RdfCanon;
import com.apicatalog.security.Digestor;
import com.apicatalog.security.vocab.SecurityContexts;
import com.apicatalog.tree.io.Tree;
import com.apicatalog.tree.io.jakcson.Jackson2Parser;
import com.apicatalog.trust.lexical.PropertyMapAccessor;
import com.apicatalog.trust.lexical.PropertyMapProcessor;
import com.apicatalog.trust.lexical.PropertyProofCursor;
import com.apicatalog.trust.model.Model;
import com.apicatalog.trust.semantic.GraphAccessor;
import com.apicatalog.trust.semantic.GraphPayloadGenerator;
import com.apicatalog.trust.semantic.GraphProcessorResources;
import com.apicatalog.trust.semantic.GraphProofCursor;
import com.apicatalog.trust.semantic.GraphUpdater;
import com.apicatalog.trust.semantic.SemanticModel;
import com.apicatalog.trust.semantic.SemanticModel.GraphCanonizer;
import com.apicatalog.web.media.MediaType;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParseException;

class Resources {

    static final DocumentLoader LOADER = StaticLoader.builder()
            .reader(Resources::read)
            .classpath(SecurityContexts.VCDM_V1,
                    SecurityContexts.context(SecurityContexts.VCDM_V1).name(), SecurityContexts.class)
            .classpath(SecurityContexts.VCDM_V2,
                    SecurityContexts.context(SecurityContexts.VCDM_V2).name(), SecurityContexts.class)
            .classpath(SecurityContexts.ED25519_2020_V1,
                    SecurityContexts.context(SecurityContexts.ED25519_2020_V1).name(), SecurityContexts.class)
            .classpath(SecurityContexts.VCDI_V2,
                    SecurityContexts.context(SecurityContexts.VCDI_V2).name(), SecurityContexts.class)
            .classpath(
                    "https://www.w3.org/ns/credentials/examples/v2",
                    "context/examples-v2.json",
                    Resources.class)
            .classpath(
                    "https://w3id.org/citizenship/v4rc1",
                    "context/citizenship-v4rc1.json",
                    Resources.class)
            .build();

    static final JsonFactory JACKSON_FACTORY = JsonFactory.builder().build();

    static final PropertyMapProcessor MAP_PROCESSOR = PropertyMapProcessor.newBuilder(Model.C14N_JCS)
            .c14n(DataIntegrityProof.TYPE_NAME, StaticJCS::canonize) // proof type specific c14n provider
            .c14n(Jcs::canonize)
            .accessor(PropertyMapAccessor::newInstance)
            .cursor(PropertyProofCursor::newInstance)
            .build();

    static final GraphProcessorResources GRAPH_PROCESSOR = GraphProcessorResources.newBuilder(Model.C14N_RDFC)
            // proof type specific c14n provider
            .c14n(Ed25519Signature2020.TYPE_URI, Ed25519Signature2020::newStaticRDFC)
            .c14n(DataIntegrityProof.TYPE_URI, StaticRDFC::newInstance)
            // document and proof default c14n provider
            .c14n(Resources::createRDFC)
            // JSON-LD processing
            .expand(Resources::expand)
            .tordf(Resources::toRDF)
            // document processing, optional customizations
            .accessor(GraphAccessor::newInstance)
            .updater(GraphUpdater::new)
            .cursor(GraphProofCursor::newInstance)
            .payload(GraphPayloadGenerator::new)
            // the processor assembly
            .build();

    static final Model DI_LEXICAL_MODEL = DataIntegrity.newModelBuilder()
            .proofProperty(DataIntegrity.PROPERTY_PROOF)
            .cryptosuite(EdDSA2022.withJCS())
            .cryptosuite(ECDSA2019.withJCS())
            .cryptosuite(MLDSA2024.get44withJCS())
            .cryptosuite(SLHDSA2024.get128withJCS())
            .processor(MAP_PROCESSOR)
            .build();

    static final Model DI_HYBRID_MODEL = DataIntegrity.newModelBuilder()
            // proof predicate - semantic processing
            .proofPredicate(DataIntegrity.PREDICATE_PROOF)
            // proof property key - lexical processing
            .proofProperty(DataIntegrity.PROPERTY_PROOF)

            // enable selected DataIntegrityProof cryptosuites
            .cryptosuite(EdDSA2022.withRDFC())
            .cryptosuite(ECDSA2019.withRDFC())
            .cryptosuite(MLDSA2024.get44withRDFC())
            .cryptosuite(SLHDSA2024.get128withRDFC())

            .cryptosuite(EdDSA2022.withJCS())
            .cryptosuite(ECDSA2019.withJCS())
            .cryptosuite(MLDSA2024.get44withJCS())
            .cryptosuite(SLHDSA2024.get128withJCS())

            // processors
            .processor(GRAPH_PROCESSOR)
            .processor(MAP_PROCESSOR)

            // the model assembly
            .build();

    static final Model DI_LEGACY_MODEL = DataIntegrity.newModelBuilder()
            // proof predicate - semantic processing
            .proofPredicate(DataIntegrity.PREDICATE_PROOF)

            // enable legacy Ed25519Signature2020 suite
            .Ed25519Signature2020()

            // processors
            .processor(GRAPH_PROCESSOR)

            // the model assembly
            .build();

    static final Digestor.Factory DIGEST_FACTORY;

    static final MessageDigest SHA_256;

    static {
        try {
            SHA_256 = MessageDigest.getInstance("SHA-256");

            DIGEST_FACTORY = (Map.<String, Digestor>of(
                    Digestor.SHA_256, SHA_256::digest,
                    Digestor.SHA_384, MessageDigest.getInstance("SHA-384")::digest))::get;

        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static final <T> Map<String, T> readMap(String name) throws IOException {
        try (var parser = Jackson2Parser.newParser(Resources.class.getResourceAsStream(name), JACKSON_FACTORY)) {
            return Tree.read(parser);
        }
    }

    static final Object read(MediaType type, Reader reader) {
        try (var parser = new Jackson2Parser(JACKSON_FACTORY.createParser(reader))) {
            return Tree.read(parser);

        } catch (JsonParseException e) {
            throw new IllegalStateException(e);

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static final Stream<String> stream() {
        return Stream.of(new File(Resources.class.getResource("").getPath()).listFiles())
                .filter(File::isFile)
                .map(File::getName);
    }

    @SuppressWarnings("unchecked")
    static final void toRDF(Object document, final SemanticModel.QuadConsumer consumer) {
        try {
            switch (document) {
            case Map<?, ?> map ->
                JsonLd.toRdf((Map<String, ?>) map, consumer::accept, Options.with(LOADER));
            case Collection<?> col ->
                JsonLd.toRdf(col, consumer::accept, Options.with(LOADER));
            default -> throw new IllegalArgumentException();
            }

        } catch (JsonLdException e) {
            throw new IllegalStateException(e);
        }
    }

    static final List<?> expand(Map<String, ?> document) {
        try {
            return (List<?>) JsonLd.expand(document, Options.with(LOADER));

        } catch (JsonLdException e) {
            throw new IllegalStateException(e);
        }
    }

    static final RDFCProcessor createRDFC() {
        return new RDFCProcessor(); // TODO reuse one instance across
    }

    private static class RDFCProcessor implements GraphCanonizer {

        private final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        private final RdfCanon canon = RdfCanon.create(SHA_256);

        @Override
        public byte[] canonize() {

            bos.reset();

            canon.provide(line -> {
                try {
                    bos.write(line.getBytes(StandardCharsets.UTF_8));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });

            return bos.toByteArray();
        }

        @Override
        public void accept(
                String subject,
                String predicate,
                String object,
                String datatype,
                String language,
                String direction,
                String graph) {
//            IO.println(subject+ " " + predicate+ " " + object+ " " + datatype+ " " + language+ " " + direction+ " " + graph);
            canon.quad(subject, predicate, object, datatype, language, direction, graph);
        }
    }
}
