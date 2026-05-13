package sk.tuke.gamestudio.service;

public interface UserService {
    /** Register new user. Throws UserServiceException if username taken. */
    void register(String username, String password) throws UserServiceException;

    /** Returns user if credentials valid, else throws UserServiceException. */
    GameUser login(String username, String password) throws UserServiceException;
}