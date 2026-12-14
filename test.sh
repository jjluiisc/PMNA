#!/bin/bash

JAVA_HOME=/usr
TOMCAT=/opt/apache-tomcat-9.0.36
QUEZADA=/Users/joelbecerramiranda/Apps/Quezada/QuezadaWEB/target/QuezadaWEB-1.0-SNAPSHOT/WEB-INF
LOG4J=${QUEZADA}/log4j.properties
CLASSPATH=

CLASSPATH=${QUEZADA}/classes:${QUEZADA}/lib/AtCloudLibrary.jar
for jar in $(ls -1 ${TOMCAT}/lib/*.jar)
do
	CLASSPATH=$CLASSPATH:$jar
done 

#echo $CLASSPATH

${JAVA_HOME}/bin/java -Dlog4j=${LOG4J} -Decommerce.home=/Users/joelbecerramiranda/ecommerce -DPROPERTIES=/Users/joelbecerramiranda/ecommerce/quezada/config/quezada.properties -cp ${CLASSPATH} mx.com.quezada.web.util.Test "$@"

