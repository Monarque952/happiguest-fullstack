FROM gradle:9.3.1-jdk21 AS build
WORKDIR /workspace
COPY . .
RUN gradle --no-daemon clean installDist

FROM eclipse-temurin:21-jre
RUN apt-get update \
    && apt-get install --no-install-recommends -y curl \
    && rm -rf /var/lib/apt/lists/*
RUN useradd --system --create-home --uid 10001 happiguest
WORKDIR /app
COPY --from=build /workspace/build/install/happiguest-backend/ ./
USER happiguest
EXPOSE 8080
ENTRYPOINT ["/app/bin/happiguest-backend"]
