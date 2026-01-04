echo "Compiling the project and running tests..."
mvn clean install

if [ $? -eq 0 ]; then
    echo "Success! Starting the application..."
    mvn spring-boot:run -e
else
    echo "Error: Build or tests failed."
fi