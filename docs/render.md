# Render demo

The [Blueprint](../render.yaml) defines one free Docker web service. The
[Dockerfile](../Dockerfile) builds Angular and includes its browser files in
the Spring Boot JAR. Both use the same origin. The demo uses the local profile
for seeded H2 data followed by the demo profile for network and request settings.
No database service, disk, MySQL password or custom domain is required.

## Publish from GitHub

1. Push the deployment files to the repository's `main` branch. The repository
   can stay private. Grant Render access to this repository through GitHub.
2. In the [Render dashboard](https://dashboard.render.com/), select **New → Blueprint**
   and connect the repository. Use `render.yaml` at the repository root.
3. Review the proposed resources. Proceed only if the workspace is free and
   the preview shows a single **Free** web service with no paid resources.
   For a strict zero-cost demo, use a workspace without a payment method.
4. Apply the Blueprint. Once healthy, open the assigned `onrender.com` URL.
   Confirm the catalog loads, complete a fictional booking and refresh its receipt.
   Use that verified address in the README and resume.

Automatic service deployments are disabled. After pushing later app changes,
choose **Manual Deploy → Deploy latest commit** on the service. Check the
[free tier limits](https://render.com/docs/free) and
[Blueprint reference](https://render.com/docs/blueprint-spec) before publishing.

## Demo limits

All visitors share a fictional customer list and visible booking history.
The demo blocks writes except checkout and limits checkout bodies to 16 KiB
with a declared length. It does not authenticate users or process payments.
Never use real customer data. The free instance can sleep after 15 minutes
without inbound traffic. A cold start can take about a minute. Sleep, restart
or redeployment resets orders and retry keys. A retry after a reset cannot
recover the original order.

## Test the combined image locally

From the repository root in PowerShell with Docker running, use

```powershell
docker build -t roamly:demo .
docker run --rm --memory 512m -p 127.0.0.1:18082:10000 -e PORT=10000 -e SPRING_PROFILES_ACTIVE=local,demo -e "JAVA_TOOL_OPTIONS=-Xmx240m -XX:ActiveProcessorCount=2" roamly:demo
```

Open [the combined site](http://127.0.0.1:18082). Stop the container with Ctrl+C.
