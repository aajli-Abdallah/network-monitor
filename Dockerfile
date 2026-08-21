# ── Stage 1: Build ────────────────────────────────────────────────────────────
FROM maven:3.9.8-eclipse-temurin-21-alpine AS builder

WORKDIR /build

# Copy POM and download dependencies first (cache layer)
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copy source and build (skip tests — run separately)
COPY src ./src
RUN mvn package -DskipTests -q

# ── Stage 2: Runtime ──────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

LABEL maintainer="Network Monitor"
LABEL description="Local network scanner and device monitor"

# Install networking tools needed for ARP scanning
RUN apk add --no-cache \
    iputils \
    net-tools \
    && rm -rf /var/cache/apk/*

# Create non-root user for security
RUN addgroup -S nmapp && adduser -S nmapp -G nmapp

WORKDIR /app

# Copy the fat JAR from builder stage
COPY --from=builder /build/target/network-monitor-*.jar app.jar

# Change ownership
RUN chown -R nmapp:nmapp /app

# Note: We run as root to allow ICMP ping and ARP table access.
# In production, consider using CAP_NET_RAW capability instead.
# USER nmapp

EXPOSE 8080

# JVM tuning for containers + enable virtual threads
ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", "app.jar"]
