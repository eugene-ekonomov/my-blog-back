FROM eclipse-temurin:21-jre

RUN useradd --uid 10001 --create-home appuser

WORKDIR /app
COPY --chown=10001:10001 build/libs/app.jar app.jar

USER 10001

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]