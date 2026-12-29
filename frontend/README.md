# Angular frontend

This Angular 20 app provides create, edit, list, and delete screens for companies, teams, projects, and project details.

The browser calls the Spring API at `http://localhost:30081` using the existing routes (for example, `/entreprise/all`). For local development, start the backend with MySQL available and use the Kubernetes port-forward:

```sh
kubectl port-forward service/spring-backend 30081:8080 -n devops
```

Build the container image from the repository root:

```sh
docker build -t angular-frontend:1.0 ./frontend
```

The development server is exposed on port 4200 and accepts host headers for the workshop's NodePort access. This setup is for local learning, not production.
