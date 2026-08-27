import os
import json
from groq import Groq

# 1. Initialize Groq Client
# Ensure you set the GROQ_API_KEY environment variable before running this script
client = Groq(
    api_key=os.environ.get("GROQ_API_KEY"),
)

def analyze_online_hack(text_or_voice_transcript):
    """
    This replaces the offline rule-engine with a powerful Online LLM (Llama 3 via Groq).
    It takes the SMS body or Voice transcript and returns a JSON risk assessment.
    """
    
    system_prompt = """
    You are an expert cybersecurity AI integrated into the ScameGo security framework. 
    Your job is to analyze incoming SMS messages or transcribed phone calls and determine if they are scams.
    
    You must output your analysis ONLY in valid JSON format with the following keys:
    - "is_scam": boolean (true/false)
    - "risk_score": integer (0 to 100)
    - "risk_level": string ("LOW", "MEDIUM", "HIGH", "CRITICAL")
    - "reason": string (a short 1-sentence explanation of why it is or isn't a scam)
    
    Look for urgency, financial requests, credential harvesting, OTP requests, and suspicious links.
    """

    user_prompt = f"Analyze the following communication:\n\n\"{text_or_voice_transcript}\""

    try:
        # 2. Call the incredibly fast Groq API (using Llama 3 8b for speed)
        chat_completion = client.chat.completions.create(
            messages=[
                {
                    "role": "system",
                    "content": system_prompt,
                },
                {
                    "role": "user",
                    "content": user_prompt,
                }
            ],
            model="llama3-8b-8192",
            temperature=0.2, # Low temperature for analytical tasks
            response_format={"type": "json_object"}, # Force JSON output
        )
        
        # 3. Parse the JSON response
        response_content = chat_completion.choices[0].message.content
        result = json.loads(response_content)
        return result
        
    except Exception as e:
        print(f"Error calling Groq API: {e}")
        return None

# --- Testing the Implementation ---
if __name__ == "__main__":
    test_cases = [
        "Dear Customer, your HDFC bank account will be blocked today. Click here to update KYC immediately: http://bit.ly/scamlink",
        "Hey man, are we still on for lunch tomorrow at 12?",
        "Which bank account? My SBI or HDFC? Please send the link again.", # Our Bait message
        "Hello sir, I am calling from Amazon customer support. You have won a lottery, please share the OTP I just sent." # Voice Transcript
    ]
    
    print("--- ScameGo Groq LLM Integration Test ---")
    for text in test_cases:
        print(f"\nAnalyzing: \"{text}\"")
        result = analyze_online_hack(text)
        print(f"Result: {json.dumps(result, indent=2)}")
