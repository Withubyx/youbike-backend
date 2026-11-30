# YouBike-API

## Table of contents
* Introduction
* Requirements
* Project structure
* Installation
* Tests
* Test users
* GitHub links

## Introduction
This backend makes it possible to build a frontend application which deliver services for Bike Companies and Cyclists.
With these services a frontend platform can be build where Bike Companies and Cyclists can connect with each other.<br>
Bike Companies and Cyclists can create an account and organize Bike Rides.
Cyclists can also add their Bikes to the platform and post Comments on each others Bikes.<br>
A YouBike frontend is also available.

## Requirements
* JDK 21 (LTS)
* Database

## Project structure
* youbike-api
  * src
    * main
      * java
        * nl.novi.youbike_api
          * controller
            * helper
          * dto
            * value_object 
          * exception
          * mapper
            * dto
              * value_object
          * model
            * enums
            * value_object
          * repository
          * security
          * service
            * helper
      * recources
        * application.properties
        * data.sql
    * test
      * java
        * nl.novi.youbike_api
          * service
      * resources
        * application-test.properties
  * uploads 
  * pom.xml

## Installation
* In application.properties set the database values.
* Install Maven.
* Run the application.

## Tests
The BikeCommentService and BikeRideService classes are tested with a 100% line coverage.<br>
Two integration tests on the CyclistController class are also implemented.

## Test users
![test users info table](data_sql_info.png)

## GitHub links
frontend:<br>
[YouBike Frontend Repository](https://github.com/Withubyx/youbike-frontend)<br>
backend:<br>
[YouBike Backend Repository](https://github.com/Withubyx/youbike-backend)