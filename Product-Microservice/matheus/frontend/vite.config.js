import { fileURLToPath } from "node:url";
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  build: {
    outDir: fileURLToPath(new URL("../src/main/resources/static", import.meta.url)),
    emptyOutDir: false,
    rollupOptions: {
      input: {
        main: fileURLToPath(new URL("./index.html", import.meta.url)),
        management: fileURLToPath(new URL("./gestao.html", import.meta.url)),
        login: fileURLToPath(new URL("./login.html", import.meta.url)),
        operations: fileURLToPath(new URL("./operacao.html", import.meta.url))
      }
    }
  },
  server: {
    proxy: {
      "/api": "http://localhost:8081",
      "/media": "http://localhost:8081"
    }
  }
});
