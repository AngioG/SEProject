# IMAGINEFRAME
## Development Mode
To run the project in Development mode it's only necessary to run the backend with the default (or DEV) profile and the
frontend with the command
```
npm run dev
```
in the ./frontend directory
## CI/CD
The changes on the application are automatically deployed on the production server during a merge request to either
the maser or a Sprint branch.
For more information on how to set up a new pipeline look at the _Deployment Manual.pdf_ file.
## Production Mode
Testing the application in production mode requires more steps.
### Set Up
First of all it's necessary to create a docker network to allow the communication with the containers:
```
docker network create imagineframe
```
Then it's necessary to create and run a MySQL container that the backend will connect to:
```
docker run --net imagineframe --name mysql-container -e MYSQL_ROOT_PASSWORD=REMOVED_DATABASE_PASSWORD -d mysql:9.2.0
```
This container will be connected to the _imagineframe_ network and will be called _mysql-container_
### Backend
To start the backend it's first of all necessary to make sure that the requests from localhost will not be blocked by
the CORS policy. In the _application-PROD.properties_ file set the last three variables to:
```
FE_url = http://localhost:3002
FE_address = http://127.0.0.1:3002
BE_url = http//localhost:8081
```
Then create the docker container utilising the command
```
docker build -t backend:latest .
```
from the ./backend directory

Finally, run the container with the command
```
docker run -d -p 8081:8080 --name backend --net imagineframe -e MYSQL_URL=mysql-container backend:latest
```
### Frontend
The process is very similar to the one for the backend. The first thing to do is to
change the environment variable in the _.env.production_ file, changing the variable to:
```
VITE_API_URL = http://localhost:8081
```
Then create the docker container utilising the command
```
docker build -t frontend:latest .
```
from the ./frontend directory

And then run the newly created container with
```
docker run -d -p 3002:80 --name frontend --net imagineframe frontend:latest
```