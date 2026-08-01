package org.example;

public class FeedService {

    public static String getFeed() {

        if (!DBUtil.isServiceUp("post-service")) {
            return "Post Service is DOWN. Cannot fetch feed.";
        }

        if (!DBUtil.isServiceUp("profile-service")) {
            return "Profile Service is DOWN. Cannot fetch feed.";
        }

        // Call services
        String posts = ServiceCaller.callService("http://localhost:8081/posts");
        String profiles = ServiceCaller.callService("http://localhost:8082/profiles");

        return "Feed: \n" + posts + "\n" + profiles;
    }

    public static void main(String[] args) {
        System.out.println(getFeed());
    }
}
