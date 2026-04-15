package sk.tuke.gamestudio.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;

public class RatingServiceRestClient implements RatingService {

    private final String url = "http://localhost:8080/api/rating";

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public void setRating(Rating rating) {
        restTemplate.postForEntity(url, rating, Rating.class);
    }

    @Override
    public double getAverageRating(String game) {
        Double result = restTemplate.getForObject(url + "/" + game, Double.class);
        return result != null ? result : 0.0;
    }

    @Override
    public void reset() {
        throw new UnsupportedOperationException("Not supported via REST");
    }
}