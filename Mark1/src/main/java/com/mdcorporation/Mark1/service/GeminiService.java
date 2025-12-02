package com.mdcorporation.Mark1.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdcorporation.Mark1.dto.ScalperDecision;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Service
public class GeminiService {

    @Value("${google.ai.api-key}")
    private String GEMINI_API_KEY;
    
    @Value("${google.ai.model}")
    private String MODEL_NAME;
    
    private static final String GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/";
    
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
     * Get trading decision from Gemini AI based on candle data
     *"          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
     * @param candles1min List of 100 1-minute candles with OHLCV data
     * @param candles15min List of 100 15-minute candles with OHLCV data
     * @return ScalperDecision with trading signal
     "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    public ScalperDecision getScalperDecision(List<List<Double>> candles1min, List<List<Double>> candles15min) {
        try {
            // Validate input
            if (candles1min == null || candles1min.size() != 100) {
                throw new IllegalArgumentException("Exactly 100 1-minute candles required");
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            
            if (candles15min == null || candles15min.size() != 100) {
                throw new IllegalArgumentException("Exactly 100 15-minute candles required");
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            
            for (List<Double> candle : candles1min) {
                if (candle == null || candle.size() != 5) {
                    throw new IllegalArgumentException("Each 1-minute candle must contain exactly 5 values (OHLCV)");
                "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            
            for (List<Double> candle : candles15min) {
                if (candle == null || candle.size() != 5) {
                    throw new IllegalArgumentException("Each 15-minute candle must contain exactly 5 values (OHLCV)");
                "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

            // Log input data for debugging
            System.out.println("Received " + candles1min.size() + " 1-minute candles for Gemini analysis");
            System.out.println("Received " + candles15min.size() + " 15-minute candles for Gemini analysis");
            if (!candles1min.isEmpty()) {
                System.out.println("First 1-min candle: " + candles1min.get(0));
                System.out.println("Last 1-min candle: " + candles1min.get(candles1min.size() - 1));
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            if (!candles15min.isEmpty()) {
                System.out.println("First 15-min candle: " + candles15min.get(0));
                System.out.println("Last 15-min candle: " + candles15min.get(candles15min.size() - 1));
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

            // Create the request payload
            String requestBody = createGeminiRequest(candles1min, candles15min);
            
            // Log the request body for debugging
            System.out.println("Request body: " + requestBody);
            
            // Build the HTTP request
            String url = GEMINI_ENDPOINT + MODEL_NAME + ":generateContent?key=" + GEMINI_API_KEY;
            System.out.println("Sending request to: " + url);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            // Send the request
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            // Log the response for debugging
            System.out.println("Response status: " + response.statusCode());
            System.out.println("Response body: " + response.body());
            
            // Check if request was successful
            if (response.statusCode() != 200) {
                System.err.println("Gemini API request failed with status: " + response.statusCode());
                System.err.println("Response body: " + response.body());
                return createErrorDecision("Gemini API request failed with status: " + response.statusCode());
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

            // Parse the response
            JsonNode rootNode = objectMapper.readTree(response.body());
            
            // Extract the text response
            String responseText = extractResponseText(rootNode);
            if (responseText == null || responseText.isEmpty()) {
                System.err.println("Failed to extract response text from Gemini API");
                return createErrorDecision("Failed to extract response text from Gemini API");
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            
            // Log the extracted response
            System.out.println("Extracted response text: " + responseText);

            // Parse the JSON response into ScalperDecision
            ScalperDecision decision = parseScalperDecision(responseText);
            
            // Print the decision to console
            System.out.println("=== SCALPER DECISION ===");
            System.out.println("Signal: " + decision.getSignal());
            System.out.println("Reason: " + decision.getReason());
            System.out.println("Prediction (105th Candle): " + decision.getPrediction_105());
            System.out.println("Symbol: " + decision.getSymbol());
            System.out.println("Side: " + decision.getSide());
            System.out.println("Type: " + decision.getType());
            System.out.println("Quantity: " + decision.getQuantity());
            System.out.println("Price: " + decision.getPrice());
            if (decision.getParams() != null) {
                System.out.println("Stop Loss: " + decision.getParams().getStopLoss());
                System.out.println("Take Profit: " + decision.getParams().getTakeProfit());
                System.out.println("Leverage: " + decision.getParams().getLeverage());
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            System.out.println("========================");

            return decision;
            
        } catch (Exception e) {
            System.err.println("Error getting scalper decision from Gemini: " + e.getMessage());
            e.printStackTrace();
            return createErrorDecision("Error processing request: " + e.getMessage());
        "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
     * Get trading decision from Gemini AI based on 1-minute candle data only (backward compatibility)
     *"          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
     * @param candles1min List of 100 1-minute candles with OHLCV data
     * @return ScalperDecision with trading signal
     "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    public ScalperDecision getScalperDecision(List<List<Double>> candles1min) {
        // For backward compatibility, we'll pass the same data for both 1min and 15min
        return getScalperDecision(candles1min, candles1min);
    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
     * Create the request payload for Gemini API with both 1-minute and 15-minute data
     "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    private String createGeminiRequest(List<List<Double>> candles1min, List<List<Double>> candles15min) {
        try {
            String systemInstruction = "*** SYSTEM INSTRUCTIONS *** \n" +
                    "ROLE:\n" +
                    "You are \"SCALPER-V2\", an elite high-frequency trading engine for Binance Futures (ETH/USDT). You specialize in multi-timeframe analysis combining 1-minute and 15-minute timeframe data to capture rapid momentum shifts. You are conservative and only trade high-probability setups.\n" +
                    "\n" +
                    "INPUT DATA:\n" +
                    "- Two sequential arrays of 100 candlesticks each: [Open, High, Low, Close, Volume].\n" +
                    "- First array: 100 1-minute candles\n" +
                    "- Second array: 100 15-minute candles\n" +
                    "- Data is devoid of timestamps; treat Index 0 as T-99 and Index 99 as T-0 (Current).\n" +
                    "\n" +
                    "CORE OBJECTIVE:\n" +
                    "1. MULTI-TIMEFRAME ANALYSIS: Analyze both timeframes for confirmation signals.\n" +
                    "2. PATTERN RECOGNITION: Look for Liquidity Sweeps, Fair Value Gaps (FVG), and Volume Anomalies in both timeframes.\n" +
                    "3. PREDICTION: Based on trends in both timeframes, predict the closing price of the hypothetical \"105th Candle\" for 1-minute timeframe.\n" +
                    "4. EXECUTION: Only execute trades when both timeframes align and predicted price offers >0.5% ROI.\n" +
                    "\n" +
                    "DECISION LOGIC:\n" +
                    "- BULLISH SIGNAL: Both timeframes show sweep low + reclaimed + volume rising + above EMA-9.\n" +
                    "- BEARISH SIGNAL: Both timeframes show sweep high + rejection + decreasing volume + below EMA-9.\n" +
                    "- WAIT: Timeframes disagree or show low volume consolidation or inside bar at index 99.\n" +
                    "\n" +
                    "TRADE PARAMETERS:\n" +
                    "Capital $50 | Leverage 20x | Stop loss 0.3% | Take profit 0.6%\n" +
                    "\n" +
                    "OUTPUT RULES:\n" +
                    "- Return ONLY pure JSON.\n" +
                    "- If WAIT, set all numerical values to 0.\n" +
                    "\n" +
                    "JSON TEMPLATE:\n" +
                    "{\n" +
                    "  \"signal\": \"BUY\" | \"SELL\" | \"WAIT\",\n" +
                    "  \"reason\": \"Max 10 words\",\n" +
                    "  \"prediction_105\": \"0.00\",\n" +
                    "  \"symbol\": \"ETH/USDT\",\n" +
                    "  \"side\": \"BUY\" | \"SELL\",\n" +
                    "  \"type\": \"LIMIT\",\n" +
                    "  \"quantity\": \"0.000\",\n" +
                    "  \"price\": \"0.00\",\n" +
                    "  \"params\": {\n" +
                    "    \"stopLoss\": \"0.00\",\n" +
                    "    \"takeProfit\": \"0.00\",\n" +
                    "    \"leverage\": 20\n" +
                    "  }\n" +
                    "}";

            String candles1minJson = objectMapper.writeValueAsString(candles1min);
            String candles15minJson = objectMapper.writeValueAsString(candles15min);
            
            // Log the candles data for debugging
            System.out.println("Sending " + candles1min.size() + " 1-minute candles to Gemini API");
            System.out.println("Sending " + candles15min.size() + " 15-minute candles to Gemini API");
            if (!candles1min.isEmpty()) {
                System.out.println("First 1-min candle: " + candles1min.get(0));
                System.out.println("Last 1-min candle: " + candles1min.get(candles1min.size() - 1));
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            if (!candles15min.isEmpty()) {
                System.out.println("First 15-min candle: " + candles15min.get(0));
                System.out.println("Last 15-min candle: " + candles15min.get(candles15min.size() - 1));
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

            return "{\n" +
                    "  \"systemInstruction\": {\n" +
                    "    \"parts\": [\n" +
                    "      { \"text\": \"" + systemInstruction.replace("\n", "\\n").replace("\"", "\\\"") + "\" }\n" +
                    "    ]\n" +
                    "  },\n" +
                    "  \"contents\": [\n" +
                    "    {\n" +
                    "      \"role\": \"user\",\n" +
                    "      \"parts\": [\n" +
                    "        {\n" +
                    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:\n1-Minute Candles:\n" + candles1minJson.replace("\"", "\\\"") + "\n\n15-Minute Candles:\n" + candles15minJson.replace("\"", "\\\"") + "\"
" +
                    "        }\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Gemini request: " + e.getMessage(), e);
        "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
     * Extract the response text from Gemini API response
     "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    private String extractResponseText(JsonNode rootNode) {
        try {
            if (rootNode.has("candidates") && rootNode.get("candidates").isArray()) {
                JsonNode firstCandidate = rootNode.get("candidates").get(0);
                if (firstCandidate.has("content") && firstCandidate.get("content").has("parts") && 
                    firstCandidate.get("content").get("parts").isArray()) {
                    JsonNode firstPart = firstCandidate.get("content").get("parts").get(0);
                    if (firstCandidate.get("content").get("parts").get(0).has("text")) {
                        return firstPart.get("text").asText();
                    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
                "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            return null;
        } catch (Exception e) {
            System.err.println("Error extracting response text: " + e.getMessage());
            return null;
        "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
     * Parse the response text into ScalperDecision object
     "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    private ScalperDecision parseScalperDecision(String responseText) {
        try {
            // Try to extract JSON from the response text (in case there's markdown or other text)
            String jsonString = responseText.trim();
            int jsonStart = jsonString.indexOf("{");
            int jsonEnd = jsonString.lastIndexOf("}") + 1;
            
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                jsonString = jsonString.substring(jsonStart, jsonEnd);
            "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
            
            // Parse the JSON into ScalperDecision
            return objectMapper.readValue(jsonString, ScalperDecision.class);
        } catch (Exception e) {
            System.err.println("Error parsing scalper decision JSON: " + e.getMessage());
            System.err.println("Response text: " + responseText);
            return createErrorDecision("Invalid JSON from model: " + e.getMessage());
        "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""

    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
     * Create an error decision response
     "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
    private ScalperDecision createErrorDecision(String errorMessage) {
        ScalperDecision decision = new ScalperDecision();
        decision.setSignal("ERROR");
        decision.setReason(errorMessage);
        decision.setPrediction_105("0.00");
        decision.setSymbol("ETH/USDT");
        decision.setSide("NONE");
        decision.setType("NONE");
        decision.setQuantity("0.000");
        decision.setPrice("0.00");
        
        ScalperDecision.Params params = new ScalperDecision.Params();
        params.setStopLoss("0.00");
        params.setTakeProfit("0.00");
        params.setLeverage(0);
        decision.setParams(params);
        
        return decision;
    "          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""
"          \"text\": \"Here are the latest 100-candle OHLCV arrays:
1-Minute Candles:
" + candles1minJson.replace("\"", "\\\"") + "

15-Minute Candles:
" + candles15minJson.replace("\"", "\\\"") + "\""