package com.car.carsales.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AIQueryServiceImpl implements AIQueryService {

    private final ChatClient chatClient;
    public AIQueryServiceImpl(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }
    @Override
    public String process(String question) {
        return generateSQL(question);
    }

    private String generateSQL(String question) {
        String prompt = """
                                You are a SQL generator.
                
                                Table: car_sales
                                Columns: id, brand, car_number, city, color, contact_number, customer_name, date_of_purchase, email, engine, fuel_type, mileage, model, payment_mode, price, state, time_of_purchase, warranty_period, year
                
                                Rules:
                Only SELECT queries
                Use only given columns
                If not related, return: INVALID
                Return only SQL
                
                                Question:
                """ + question;

        return chatClient.prompt().user(prompt).call().content().trim();




    }
}
