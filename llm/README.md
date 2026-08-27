# ScameGo - Online LLM Features (Groq API)

This folder contains the **Online Architecture** alternative for the ScameGo framework. 

During the hackathon, you pitched the **Offline Firmware** approach for maximum privacy and zero latency. However, if judges or investors ask, *"How would you improve the AI's accuracy for extremely complex, conversational scams?"*, you can show them this folder.

This proves you have already architected the pathway to integrate cloud-based frontier models (like Llama 3) via the **Groq API** for lightning-fast, highly accurate contextual analysis.

## Contents

1. **`groq_scam_analyzer.py`**: A Python backend script demonstrating how to feed intercepted SMS or IVR voice transcripts into Llama 3. It enforces strict JSON outputs to seamlessly integrate with your existing App logic (`risk_score` and `risk_level`).
2. **`GroqApiService.kt`**: An Android Kotlin implementation using `OkHttp3`. This shows how you would replace the offline `analyzeOfflineHack(text: String)` function in `MainActivity.kt` with an asynchronous network call to Groq directly from the Android device.

## How it works

1. Instead of counting keywords (Offline Mode), the Online Mode sends the raw text to Groq.
2. The System Prompt instructs the model to act as the "ScameGo AI" and forces it to reply in JSON format (e.g., `{"risk_score": 95, "risk_level": "CRITICAL"}`).
3. Groq's LPUs process the inference in milliseconds.
4. The Kotlin/Python app parses the JSON and triggers the exact same Guardian SOS and UI blocks that you already built.

## Running the Python Demo

If you want to run the Python demo to test the accuracy:
```bash
pip install groq
export GROQ_API_KEY="your_actual_key_here"
python groq_scam_analyzer.py
```
