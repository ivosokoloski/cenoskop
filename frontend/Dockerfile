# Frontend image (docs/plan.md, step 9): build the static files, serve them with Caddy.

# 1) Build. Static files are the same for every CPU, so build on this machine's CPU.
FROM --platform=$BUILDPLATFORM node:22-alpine AS build
WORKDIR /app
RUN npm install -g pnpm@12

# Dependencies first: this layer is reused while these two files do not change.
COPY package.json pnpm-lock.yaml ./
RUN pnpm install --frozen-lockfile

COPY . .
RUN pnpm build

# 2) Run. Only the web server and the built files, no Node.
FROM caddy:2-alpine
COPY --from=build /app/dist /usr/share/caddy
