package dk.cphbusiness.flightdemo;

import com.fasterxml.jackson.databind.ObjectMapper;
import dk.cphbusiness.flightdemo.dtos.FlightDTO;
import dk.cphbusiness.flightdemo.dtos.FlightInfoDTO;
import dk.cphbusiness.utils.Utils;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Purpose:
 *
 * @author: Thomas Hartmann
 */
public class FlightReader {

    public static void main(String[] args) {
        try {
            List<FlightDTO> flightList = getFlightsFromFile("flights.json");
            List<FlightInfoDTO> flightInfoDTOList = getFlightInfoDetails(flightList);
            flightInfoDTOList.forEach(System.out::println);
            System.out.println(calculateTotalFlightTimeForAirline(flightInfoDTOList, "Lufthansa"));
            allFlightsBetweenTwoAirports("Fukuoka", "Haneda Airport", flightInfoDTOList);
            allFlightThatLeaveBefore(LocalDateTime.of(2025, 8, 15, 2, 0), flightInfoDTOList);
            averageFlightTimeForAirline(flightInfoDTOList, "ANA");
            sortByArrivalTime(flightInfoDTOList);
            calculateTotalFlightTimeForAirline(flightInfoDTOList);
            sortByDuration(flightInfoDTOList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<FlightDTO> getFlightsFromFile(String filename) throws IOException {

        ObjectMapper objectMapper = Utils.getObjectMapper();

        // Deserialize JSON from a file into FlightDTO[]
        FlightDTO[] flightsArray = objectMapper.readValue(Paths.get("flights.json").toFile(), FlightDTO[].class);

        // Convert to a list
        List<FlightDTO> flightsList = List.of(flightsArray);
        return flightsList;
    }

    public static List<FlightInfoDTO> getFlightInfoDetails(List<FlightDTO> flightList) {
        List<FlightInfoDTO> flightInfoList = flightList.stream()
           .map(flight -> {
                LocalDateTime departure = flight.getDeparture().getScheduled();
                LocalDateTime arrival = flight.getArrival().getScheduled();
                Duration duration = Duration.between(departure, arrival);
                FlightInfoDTO flightInfo =
                        FlightInfoDTO.builder()
                            .name(flight.getFlight().getNumber())
                            .iata(flight.getFlight().getIata())
                            .airline(flight.getAirline().getName())
                            .duration(duration)
                            .departure(departure)
                            .arrival(arrival)
                            .origin(flight.getDeparture().getAirport())
                            .destination(flight.getArrival().getAirport())
                            .build();

                return flightInfo;
            })
        .toList();
        return flightInfoList;
    }

    public static long calculateTotalFlightTimeForAirline(List<FlightInfoDTO> flightlist, String airline) throws IOException {
        long time = flightlist.stream()
                .filter(airlineName -> airlineName.getAirline() != null)
                .filter(airlineName -> airlineName.getAirline().equals(airline))
                .map(FlightInfoDTO::getDuration)
                .mapToLong(Duration::toMinutes)
                .sum();

        return time;
    }

    public static void allFlightsBetweenTwoAirports(String airport1, String airport2,List<FlightInfoDTO>  list){
         list.stream()
                .filter(flight -> flight.getOrigin() != null)
                .filter(flight -> flight.getDestination() != null)
                .filter(flight -> flight.getOrigin().equals(airport1) || flight.getOrigin().equals(airport2))
                .filter(flight -> flight.getDestination().equals(airport2) || flight.getDestination().equals(airport1))
                .map(FlightInfoDTO::getName)
                 .forEach(System.out::println);
    }

    public static void allFlightThatLeaveBefore(LocalDateTime time, List<FlightInfoDTO>  list){
        list.stream()
                .filter(flight -> flight.getDeparture().isBefore(time))
                .map(FlightInfoDTO::getName)
                .forEach(System.out::println);
    }

    public static void averageFlightTimeForAirline(List<FlightInfoDTO> flightlist, String airline){
        OptionalDouble average = flightlist.stream()
                        .filter(flight -> flight.getAirline() != null)
                .filter(flight -> flight.getAirline().equals(airline))
                .map(FlightInfoDTO::getDuration)
                .mapToLong(Duration::toMinutes)
                .average();

        System.out.println(average.getAsDouble());
    }

    public static void sortByArrivalTime(List<FlightInfoDTO> flightlist){
        flightlist.stream()
                .sorted(Comparator.comparing(FlightInfoDTO::getArrival))
                .forEach(System.out::println);
    }

    public static void calculateTotalFlightTimeForAirline(List<FlightInfoDTO> flightlist){
        Map<String, Long> averagetime = flightlist.stream()
                .filter(flight -> flight.getAirline() != null)
                .collect(Collectors.groupingBy(FlightInfoDTO::getAirline, Collectors.summingLong(flight -> flight.getDuration().getSeconds())));

        System.out.println(averagetime);
    }

    public static void sortByDuration(List<FlightInfoDTO> flightlist){
        flightlist.stream()
                .sorted(Comparator.comparing(FlightInfoDTO::getDuration))
                .forEach(System.out::println);
    }


}
