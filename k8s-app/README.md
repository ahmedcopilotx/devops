# Local Kubernetes deployment

This deployment follows the three-tier workshop layout and uses the API routes in this repository. The Angular app calls `http://localhost:30081` directly; this backend does not use an `/api` context path.

## Build images

From the repository root:

```sh
docker build -t medowars1/devops:latest .
docker build -t angular-frontend:1.0 ./frontend
```

This repo includes a kind cluster config that maps the workshop's browser ports to the local machine. Create the cluster and make the locally built images available to its node:

```sh
kind create cluster --name devops --config k8s-app/kind-config.yaml --wait 5m
kind load docker-image medowars1/devops:latest angular-frontend:1.0 --name devops
kubectl cluster-info --context kind-devops
```

For Minikube, use `minikube image load` instead. Docker Desktop Kubernetes can use the local images directly.

## Create local database credentials

`mysql/secret.yaml` is intentionally ignored by Git. Copy the sample, replace both password values, then create the namespace and resources:

```sh
cp mysql/secret.example mysql/secret.yaml
# Edit mysql/secret.yaml and set local passwords before applying it.
kubectl apply -f namespace.yaml
kubectl apply -f mysql/
kubectl rollout status deployment/mysql -n devops
kubectl apply -k backend/
kubectl rollout status deployment/spring-backend -n devops
kubectl apply -f frontend/
kubectl rollout status deployment/frontend -n devops
```

The database user/password and database name must match across the Secret and ConfigMap. Do not commit `mysql/secret.yaml`.

## Access and verify

Open `http://localhost:30080`. The frontend Service uses client-IP session affinity so one browser remains on the same Angular development server while Vite serves optimized modules. The frontend calls the backend at `http://localhost:30081`; the backend allows browser requests only from `http://localhost:30080`.

```sh
kubectl get all,configmap,secret,pvc -n devops
kubectl get pv
kubectl get pods -n devops -w
```

The API endpoints are `/entreprise/all`, `/equipe/all`, `/projet/all`, and `/projet-detaille/all`. For Minikube/kind, port-forward the frontend and backend Services to local ports `30080` and `30081` before opening the page.

The MySQL PV uses local `hostPath` storage for this workshop only. Namespace cleanup does not delete a PV with reclaim policy `Retain`; inspect it and its data before removing either.

## Jenkins deployment

The Jenkins pipeline polls the `main` branch every five minutes. After the build, tests, and SonarQube quality gate pass, it pushes the backend image, loads it into the local `devops` kind cluster, applies the backend resources with `kubectl apply -k backend/`, and waits for the Deployment and API to become ready. The cluster must already have the MySQL and frontend resources installed.

On the Jenkins host, `kubectl` and `kind` must be available on `PATH`, and Jenkins must have a kubeconfig at `/var/lib/jenkins/.kube/config` for the `kind-devops` context.
