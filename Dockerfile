FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/*.jar /app/app.jar

RUN useradd -m appuser \
 && mkdir -p /var/app/uploads \
 && chown -R appuser:appuser /var/app/uploads

USER appuser
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
