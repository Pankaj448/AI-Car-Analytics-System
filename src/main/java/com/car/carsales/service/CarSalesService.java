package com.car.carsales.service;

import com.car.carsales.dto.MonthlyCountDto;
import com.car.carsales.dto.UploadSalesResponse;
import com.car.carsales.dto.YearlyCountDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface CarSalesService {

    UploadSalesResponse uploadCsv(MultipartFile file) throws IOException;

    List<YearlyCountDto> getYearlyCount();

    List<MonthlyCountDto> getMonthlyCountByYear(int year);



}
