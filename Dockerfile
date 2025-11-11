FROM eclipse-temurin:latest
COPY . /var/www/java
WORKDIR /var/www/java
# compile all java sources and output class files into package folders
RUN javac -d . *.java
# run the server by its package-qualified name and expose the port
EXPOSE 6789
CMD ["java", "-cp", ".", "sock.Server"]
