package pl.inz.zamowieniabackend.summaries;

import java.sql.Date;

public record ProductDailySalesSummary(Date date, Double quantity, Double price){
}
