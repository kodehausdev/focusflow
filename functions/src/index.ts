import * as functions from "firebase-functions/v1"; // Explicit V1 import
import * as https from "https";

interface GeminiConfig {
  key: string;
  api_host?: string;
  path_prefix?: string;
}

const geminiConfig = functions.config().gemini as GeminiConfig;
const GEMINI_API_KEY = geminiConfig.key;

if (!GEMINI_API_KEY) {
  functions.logger.error(
    "CRITICAL: Gemini API key is not configured. " +
      "Set it with `firebase functions:config:set " +
      "gemini.key=\"YOUR_API_KEY\"`" // Adjusted for max-len
  );
}

const GEMINI_API_HOST =
  geminiConfig.api_host || "generativelanguage.googleapis.com";
const GEMINI_API_PATH_PREFIX =
  geminiConfig.path_prefix || "/v1beta/models/";

export const generatePlanProxy = functions
  .runWith({
    timeoutSeconds: 120,
    memory: "256MB",
  })
  .https.onRequest(
    async (request: functions.https.Request, response: functions.Response) => {
      response.set("Access-Control-Allow-Origin", "*");
      response.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
      response.set(
        "Access-Control-Allow-Headers",
        "Content-Type, Authorization"
      );

      if (request.method === "OPTIONS") {
        response.status(204).send("");
        return;
      }

      if (request.method !== "POST") {
        functions.logger.warn(
          "Received non-POST request:",
          request.method
        );
        response.status(405).send("Method Not Allowed");
        return;
      }

      const appRequestBody = request.body;
      functions.logger.info(
        "Received request body from app:",
        appRequestBody // This might be long, log specific parts if needed
      );

      const isRequestBodyInvalid =
        !appRequestBody ||
        !appRequestBody.contents ||
        !Array.isArray(appRequestBody.contents) ||
        appRequestBody.contents.length === 0 ||
        !appRequestBody.contents[0].parts ||
        !Array.isArray(appRequestBody.contents[0].parts) ||
        appRequestBody.contents[0].parts.length === 0 ||
        typeof appRequestBody.contents[0].parts[0].text !== "string";

      if (isRequestBodyInvalid) {
        functions.logger.error(
          "Invalid request body structure from app:",
          appRequestBody // This might be long
        );
        response
          .status(400)
          .send(
            "Invalid request body: Missing or malformed prompt text " +
              "in 'contents[0].parts[0].text'."
          );
        return;
      }

      if (!GEMINI_API_KEY) {
        functions.logger.error(
          "Gemini API key is missing. Cannot proceed."
        );
        response
          .status(500)
          .send({error: "Server configuration error: API key missing."});
      }

      const geminiModel = "gemini-pro:generateContent";
      const geminiApiPath = `${GEMINI_API_PATH_PREFIX}${geminiModel}`;

      const geminiRequestBody = JSON.stringify({
        contents: appRequestBody.contents,
      });

      const apiKeyStatus = GEMINI_API_KEY ? "Yes" : "NO (CRITICAL!)";
      // Adjusted for max-len
      functions.logger.info(
        `Making request to Gemini: HOST=${GEMINI_API_HOST}, ` +
          `PATH=${geminiApiPath}, KEY_USED=${apiKeyStatus}`
      );
      // Adjusted for max-len, and object-curly-spacing if logger stringifies
      functions.logger.debug("Gemini request body:", {
        body: geminiRequestBody,
      });

      const options: https.RequestOptions = {
        hostname: GEMINI_API_HOST,
        path: `${geminiApiPath}?key=${GEMINI_API_KEY}`,
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
      };

      const geminiReq = https.request(options, (geminiRes) => {
        let data = "";
        geminiRes.setEncoding("utf8");

        geminiRes.on("data", (chunk) => {
          data += chunk;
        });

        geminiRes.on("end", () => {
          functions.logger.info(
            "Received response from Gemini. Status:",
            geminiRes.statusCode
          );
          // Adjusted for max-len and object-curly-spacing
          functions.logger.debug("Gemini raw response data:", {
            data: data.substring(0, 50) + "...", // Log snippet if too long
          });

          const statusCode = geminiRes.statusCode || 500;

          try {
            const jsonData = JSON.parse(data);
            if (statusCode >= 200 && statusCode < 300) {
              response.status(statusCode).send(jsonData);
            } else {
              // Adjusted for max-len and object-curly-spacing
              functions.logger.error("Error from Gemini API:", {
                response: jsonData,
              });
              response.status(statusCode).send(jsonData);
            }
          } catch (parseError: unknown) {
            // Adjusted for max-len and object-curly-spacing
            functions.logger.error("Gemini response parsing error:", {
              error: parseError,
              rawData: data.substring(0, 50) + "...", // Log snippet
            });
            const errMessage =
              parseError instanceof Error ?
                parseError.message :
                "Unknown parsing error";
            response.status(500).send({
              error: "Failed to parse Gemini response",
              details: errMessage,
            });
          }
        });
      });

      geminiReq.on("error", (error: Error) => {
        // Adjusted for max-len and object-curly-spacing
        functions.logger.error("Error calling Gemini API:", {
          error: error.message,
        });
        response.status(500).send({
          error: "Failed to call Gemini API",
          details: error.message,
        });
      });

      geminiReq.write(geminiRequestBody);
      geminiReq.end();
    }
  );
// Ensure there's a newline character at the very end of this file for eol-last
