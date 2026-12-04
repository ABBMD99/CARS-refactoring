import random

from locust import HttpUser, task

INJURIES = ["HEAD", "CHEST", "LEFT_ARM", "RIGHT_ARM", "TORSO", "LEFT_LEG", "RIGHT_LEG"]


class Reporter(HttpUser):

    @task(3)
    def submit_report(self):
        self.client.post("/accidents", name="POST /accidents", json={
            "patientName": f"Load test {random.randint(1, 1_000_000)}",
            "severity": random.randint(0, 3),
            "sex": random.choice(["MALE", "FEMALE", "OTHER"]),
            "injuries": random.sample(INJURIES, k=random.randint(1, 3)),
            "description": "load test",
        })

    @task(1)
    def health(self):
        self.client.get("/health", name="GET /health")
