# Tenancy Context Overview

The application supports a lightweight tenancy context so that audit logs and operational telemetry can be correlated with individual tenants and requests. The `TenancyContextFilter` inspects the `X-Tenant-ID` and `X-Request-ID` headers on every HTTP call. When they are absent, it defaults to the `default` tenant and generates a UUID request identifier. The resolved values are stored in a thread-local `TenancyContext` and are attached to audit log entries, JWT-authenticated requests, and outbound log messages.

In a multi-tenant deployment you can replace the default filter logic with a resolver that maps domains or authentication claims to tenants. The retention service and audit repository already persist tenant identifiers, so operational pipelines (ELK, OpenTelemetry) can ingest per-tenant metrics or apply GDPR retention per tenant. The request identifier gives downstream tooling a stable handle to trace all events generated while servicing a call.
