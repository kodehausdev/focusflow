module.exports = {
  root: true,
  env: {
    es6: true,
    node: true,
  },
  ignorePatterns: [
    "/lib/**/*",        // Ignore compiled files
    "/generated/**/*",
      "node_modules",    // Ignore node_modules"// Ignore generated files
  ],
  overrides: [
    {
      files: ["*.js", ".eslintrc.js"],
      parserOptions: {
        project: null, // Avoid parsing project-based TS on JS config files
      },
    },
    {
      files: ["src//*.ts"],
      parser: "@typescript-eslint/parser",
      parserOptions: {
        project: ["./tsconfig.json", "./tsconfig.dev.json"],
        sourceType: "module",
        tsconfigRootDir: __dirname,
      },
      plugins: ["@typescript-eslint", "import"],
      extends: [
        "eslint:recommended",
        "plugin:import/errors",
        "plugin:import/warnings",
        "plugin:import/typescript",
        "google",
        "plugin:@typescript-eslint/recommended",
      ],
      rules: {
        "quotes": ["error", "double"],
        "import/no-unresolved": 0,
        "indent": ["error", 2],
     },
}
]
};