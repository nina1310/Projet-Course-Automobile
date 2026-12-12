FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
COPY build/CourseAutomobile.jar app.jar
ENV LANG=C.UTF-8
USER app
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--auto"]
