#!/bin/sh

cd war
# rm WEB-INF/classes -Rf
# rm WEB-INF/deploy -Rf
jar cvf and-my-axe-0.1.war .
cd ..

java -jar jetty-runner-8.1.0.RC5.jar war/and-my-axe-0.1.war
# python3 -m http.server
