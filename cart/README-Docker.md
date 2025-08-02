# Docker Setup for Cart Application

This document explains how to use Docker with the Cart application.

## Prerequisites

- Docker installed on your system
- Docker Compose installed on your system

## Quick Start

### Development Environment

1. **Build and start the application:**
   ```bash
   docker-compose up --build
   ```

2. **Run in background:**
   ```bash
   docker-compose up -d --build
   ```

3. **Stop the application:**
   ```bash
   docker-compose down
   ```

### Production Environment

1. **Build and start for production:**
   ```bash
   docker-compose -f docker-compose.prod.yml up --build
   ```

2. **Run in background:**
   ```bash
   docker-compose -f docker-compose.prod.yml up -d --build
   ```

## Docker Commands

### Building the Image
```bash
docker build -t cart-app .
```

### Running the Container
```bash
docker run -p 3000:3000 cart-app
```

### Viewing Logs
```bash
# For docker-compose
docker-compose logs -f

# For individual container
docker logs <container_id>
```

### Accessing the Container Shell
```bash
docker exec -it <container_id> /bin/sh
```

## Environment Variables

The application uses the following environment variables:
- `NODE_ENV`: Set to 'development' or 'production'
- `PORT`: The port the application runs on (default: 3000)

## Volumes

In development mode, the following volumes are mounted:
- `.:/app`: Maps the current directory to `/app` in the container
- `/app/node_modules`: Preserves node_modules in the container

## Networks

The application uses a custom bridge network called `cart-network` for isolation.

## Troubleshooting

1. **Port already in use:**
   - Change the port mapping in docker-compose.yml
   - Example: `"3001:3000"` to use port 3001 on host

2. **Permission issues:**
   - Ensure Docker has proper permissions
   - Run `docker system prune` to clean up unused resources

3. **Build failures:**
   - Check that all files are present
   - Verify package.json and yarn.lock are up to date 