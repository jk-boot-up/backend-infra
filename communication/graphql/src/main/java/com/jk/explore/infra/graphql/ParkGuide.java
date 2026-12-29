package com.jk.explore.infra.graphql;

import graphql.ExecutionInput;
import graphql.ExecutionResult;
import graphql.GraphQL;
import graphql.analysis.MaxQueryDepthInstrumentation;
import graphql.schema.DataFetcher;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import org.dataloader.DataLoader;
import org.dataloader.DataLoaderFactory;
import org.dataloader.DataLoaderRegistry;

/** The GraphQL server: the schema says what can be asked, and a small function fetches each part. */
final class ParkGuide {

    private static final int DEEPEST = 6;

    private final GraphQL graphql;
    private final ParkOffice office;

    ParkGuide(ParkOffice office, boolean collectRangers) throws IOException {
        this.office = office;
        DataFetcher<?> ranger = collectRangers
                ? asked -> {
                    ParkOffice.Trail trail = asked.getSource();
                    DataLoader<String, ParkOffice.Ranger> rangers = asked.getDataLoader("rangers");
                    return rangers.load(trail.rangerId());
                }
                : asked -> office.ranger(asked.<ParkOffice.Trail>getSource().rangerId());
        RuntimeWiring wiring = RuntimeWiring.newRuntimeWiring()
                .type("Query", type -> type
                        .dataFetcher("trail", asked -> office.trail(asked.getArgument("name")))
                        .dataFetcher("trails", asked -> office.trails()))
                .type("Mutation", type -> type.dataFetcher("reportSighting",
                        asked -> office.sighting(asked.getArgument("trail"), asked.getArgument("animal"))))
                .type("Trail", type -> type
                        .dataFetcher("ranger", ranger)
                        .dataFetcher("weather", asked -> {
                            throw new IllegalStateException("the weather station is asleep");
                        }))
                .type("Ranger", type -> type.dataFetcher("trails",
                        asked -> office.trailsOf(asked.<ParkOffice.Ranger>getSource().id())))
                .build();
        try (Reader file = new InputStreamReader(ParkGuide.class.getResourceAsStream("/park.graphqls"), StandardCharsets.UTF_8)) {
            TypeDefinitionRegistry types = new SchemaParser().parse(file);
            GraphQLSchema schema = new SchemaGenerator().makeExecutableSchema(types, wiring);
            graphql = GraphQL.newGraphQL(schema).instrumentation(new MaxQueryDepthInstrumentation(DEEPEST)).build();
        }
    }

    ExecutionResult ask(String question) {
        DataLoader<String, ParkOffice.Ranger> rangers = DataLoaderFactory.newDataLoader(
                ids -> CompletableFuture.completedFuture(office.rangers(ids)));
        return graphql.execute(ExecutionInput.newExecutionInput(question)
                .dataLoaderRegistry(DataLoaderRegistry.newRegistry().register("rangers", rangers).build()));
    }
}
