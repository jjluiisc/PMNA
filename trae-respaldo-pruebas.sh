#!/bin/bash

scp jbecerra@unirefacciones.com.mx:./quezada-respaldo-full-pruebas.zip .
unzip -o quezada-respaldo-full-pruebas.zip

/usr/local/mysql/bin/mysql -u syda -psY%_3srew -e "drop database quezada;"
/usr/local/mysql/bin/mysql -u syda -psY%_3srew -e "create database quezada;"

d() { /usr/local/mysql/bin/mysql -u syda -psY%_3srew quezada; } 
d < quezada-respaldo-full.sql 
d < rename-tables.sql 

rm quezada-respaldo-*

