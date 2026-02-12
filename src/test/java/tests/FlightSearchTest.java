package tests;

import base.BaseTest;
import pages.HomePage;
import pages.ResultsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class FlightSearchTest extends BaseTest {

    @Test
    public void searchChennaiToBengaluruWithPassengers() {
        HomePage home = new HomePage(driver, wait)
                .open()
                .setFromChennai()
                .setToBengaluru()
                .pickDepartureDay("18",false)
               // .pickNextMonthDay()


               // .pickDayInNextMonth()
                .setPassengers(2, 1);
               // .setClassBusiness();  // Adults=2, Children=1

        ResultsPage results = home.search();

        List<ResultsPage.FlightRow> flights = results.getAllFlights();
        Assert.assertTrue(flights.size() > 0, "No flights returned");


        ResultsPage.FlightRow first = flights.get(0);

        // ✅ Assertion #1: Airline should not be blank
        Assert.assertTrue(first.airline != null && !first.airline.trim().isEmpty(),
                "First flight airline should not be blank");

        // ✅ Assertion #2: Price should be a valid positive number
        Assert.assertTrue(first.price != null && first.price.replaceAll("[^0-9]", "").length() > 0,
                "First flight price should contain digits");

        int priceValue = Integer.parseInt(first.price.replaceAll("[^0-9]", ""));
        Assert.assertTrue(priceValue > 0, "First flight price should be greater than 0");


        System.out.println("Total flights: " + flights.size());
        for (int i = 0; i < flights.size(); i++) {
            ResultsPage.FlightRow f = flights.get(i);
            System.out.printf("Flight %d -> Airline: %s | Departure: %s | Price: %s%n",
                    i + 1, f.airline, f.departure, f.price);
        }
    }
}
