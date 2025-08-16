package com.example.ocr.service;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.google.cloud.documentai.v1.Document;
import com.google.cloud.documentai.v1.DocumentProcessorServiceClient;
import com.google.cloud.documentai.v1.ProcessRequest;
import com.google.cloud.documentai.v1.ProcessResponse;
import com.google.cloud.documentai.v1.ProcessorName;
import com.google.cloud.documentai.v1.RawDocument;
import com.google.protobuf.ByteString;

@Service
public class PedimentoService {

    private static final String PROJECT_ID = "1023617177109";
    private static final String LOCATION = "us";
    private static final String PROCESSOR_ID = "1638d74610cdbb0";

    public Map<String, Object> processPedimento(String filePath) throws Exception {
        byte[] fileBytes = Files.readAllBytes(Paths.get(filePath));

        try (DocumentProcessorServiceClient client = DocumentProcessorServiceClient.create()) {
            ProcessorName name = ProcessorName.of(PROJECT_ID, LOCATION, PROCESSOR_ID);

            RawDocument rawDocument = RawDocument.newBuilder()
                    .setContent(ByteString.copyFrom(fileBytes))
                    .setMimeType("application/pdf")
                    .build();

            ProcessRequest request = ProcessRequest.newBuilder()
                    .setName(name.toString())
                    .setRawDocument(rawDocument)
                    .build();

            ProcessResponse result = client.processDocument(request);
            Document doc = result.getDocument();

            Map<String, Object> extractedFields = new HashMap<>();

            // --- 1. Extract top-level fields ---
            String[] topFields = {
                    "RFC", "CURP", "Aduana", "FechaEntrada", "FechaPago", "FacturaNo"
            };

            for (Document.Entity entity : doc.getEntitiesList()) {
                for (String field : topFields) {
                    if (entity.getType().equals(field)) {
                        extractedFields.put(field, extractEntityText(doc, entity));
                    }
                }
            }

            // --- 2. Extract Partidas as nested objects ---
            List<Map<String, Object>> partidasList = new ArrayList<>();

            for (Document.Entity entity : doc.getEntitiesList()) {
                if ("Partidas".equals(entity.getType())) {
                    Map<String, Object> partidaMap = new HashMap<>();
                    for (Document.Entity child : entity.getPropertiesList()) {
                        String childName = child.getType(); // Codigo, Modelo, Descripcion, ValorUSD
                        partidaMap.put(childName, extractEntityText(doc, child));
                    }
                    partidasList.add(partidaMap);
                }
            }

            extractedFields.put("Partidas", partidasList);

            return extractedFields;
        }
    }

    // Helper: extract text using MentionText or TextAnchor
    private String extractEntityText(Document doc, Document.Entity entity) {
        String mentionText = entity.getMentionText();
        if (mentionText != null && !mentionText.isEmpty()) {
            return mentionText.trim();
        } else if (entity.getTextAnchor().getTextSegmentsCount() > 0) {
            StringBuilder sb = new StringBuilder();
            for (Document.TextAnchor.TextSegment segment : entity.getTextAnchor().getTextSegmentsList()) {
                int start = (int) segment.getStartIndex();
                int end = (int) segment.getEndIndex();
                sb.append(doc.getText().substring(start, end));
            }
            return sb.toString().trim();
        }
        return "";
    }
}