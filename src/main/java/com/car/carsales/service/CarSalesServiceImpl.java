package com.car.carsales.service;

import com.car.carsales.dto.MonthlyCountDto;
import com.car.carsales.dto.UploadSalesResponse;
import com.car.carsales.dto.YearlyCountDto;
import com.car.carsales.entity.CarSales;
import com.car.carsales.repository.CarSalesRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CarSalesServiceImpl implements CarSalesService {

    private final CarSalesRepository repository;

    // ✅ FIX 1: Correct date format matching CSV (dd-MM-yyyy)
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public CarSalesServiceImpl(CarSalesRepository repository) {
        this.repository = repository;
    }

    @Override
    public UploadSalesResponse uploadCsv(MultipartFile file) {
        int totalRecords = 0;
        int failCount = 0;

        List<CarSales> carSalesList = new ArrayList<>();

        try (BufferedReader fileReader =
                     new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setIgnoreHeaderCase(true)
                    .setTrim(true)
                    .build();

            CSVParser csvParser = CSVParser.parse(fileReader, csvFormat);

            for (CSVRecord record : csvParser) {
                totalRecords++;
                try {
                    String carNumber = record.get("Car Number");

                    // Duplicate check
                    if (repository.existsByCarNumber(carNumber)) {
                        failCount++;
                        continue;
                    }

                    CarSales carSales = new CarSales();

                    carSales.setCarNumber(carNumber);
                    carSales.setBrand(record.get("Brand"));
                    carSales.setModel(record.get("Model"));
                    carSales.setColor(record.get("Color"));
                    carSales.setYear(Integer.parseInt(record.get("Year")));

                    // ✅ FIX 1: Correct date format
                    carSales.setDateOfPurchase(
                            LocalDate.parse(record.get("Date of Purchase"), DATE_FORMATTER)
                    );

                    carSales.setTimeOfPurchase(
                            LocalTime.parse(record.get("Time of Purchase"))
                    );

                    // ✅ FIX 2: Exact header names matching CSV
                    carSales.setPrice(Long.parseLong(record.get("Price (Rs)")));
                    carSales.setMileage(Double.parseDouble(record.get("Mileage (km/l)")));
                    carSales.setEngine(Integer.parseInt(record.get("Engine (cc)")));

                    carSales.setFuelType(record.get("Fuel Type"));
                    carSales.setPaymentMode(record.get("Payment Mode"));
                    carSales.setSate(record.get("State")); // ⚠️ typo in setter, fix when possible
                    carSales.setCity(record.get("City"));
                    carSales.setCustomerName(record.get("Customer Name"));

                    // ✅ FIX 3: Handle scientific notation phone numbers (e.g. 9.14E+11)
                    carSales.setContactNumber(parseContactNumber(record.get("Contact Number")));

                    carSales.setEmail(record.get("Email"));

                    // ✅ FIX 2: Exact header name matching CSV
                    carSales.setWarrantyPeriod(Integer.parseInt(record.get("Warranty Period (years)")));

                    carSalesList.add(carSales);

                } catch (Exception e) {
                    // ✅ FIX 4: Increment failCount on any error
                    failCount++;
                    System.out.println("Error in record: " + record);
                }
            }

            // Save all valid records at once
            repository.saveAll(carSalesList);

        } catch (IOException ex) {
            throw new RuntimeException("Failed to process CSV file", ex);
        }

        int successCount = totalRecords - failCount;
        return new UploadSalesResponse(totalRecords, successCount, failCount);
    }

    @Override
    public List<YearlyCountDto> getYearlyCount() {

        return repository.getYearlyCount();
    }

    @Override
    public List<MonthlyCountDto> getMonthlyCountByYear(int year) {
        List<MonthlyCountDto> data = repository.getMonthlyCountByYear(year);

        Map<Integer,Long> map=data.stream()
                .collect(Collectors.toMap(
                        MonthlyCountDto::month,
                        MonthlyCountDto::count
                ));
        List<MonthlyCountDto> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            result.add(
                    new MonthlyCountDto(
                            i,
                            map.getOrDefault(i, 0L)
                    )
            );
        }
        return result;
    }



    /**
     * Handles phone numbers exported from Excel in scientific notation (e.g. "9.14E+11").
     * Converts them back to a proper numeric string.
     */
    private String parseContactNumber(String raw) {
        if (raw == null || raw.isBlank()) return raw;
        try {
            if (raw.toUpperCase().contains("E")) {
                return String.valueOf((long) Double.parseDouble(raw));
            }
        } catch (NumberFormatException e) {
            // Not a number, return as-is
        }
        return raw;
    }
}