import { defineConfig } from "orval";

export default defineConfig({
  matchingApp: {
    input: {
      target: "../src/main/resources/openapi/openapi.yaml",
    },
    output: {
      mode: "tags-split",
      target: "src/lib/api/generated/endpoints",
      schemas: "src/lib/api/generated/models",
      client: "react-query",
      httpClient: "fetch",
      override: {
        mutator: {
          path: "src/lib/api/mutator/custom-fetch.ts",
          name: "customFetch",
        },
      },
      clean: true,
    },
  },
});
