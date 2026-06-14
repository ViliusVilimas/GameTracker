package lt.viko.eif.GameTracker.dto;

import java.util.List;

/**
 * DTO for User Information sent to front-end
 * Contains: Name, steam profile, friend list
 */
public class UserInfoDto {
    private String name;
    private SteamDtos.SteamUserDto steamProfile;
    private List<FriendDto> friendList;

    public UserInfoDto() {}

    public UserInfoDto(String name, SteamDtos.SteamUserDto steamProfile, List<FriendDto> friendList) {
        this.name = name;
        this.steamProfile = steamProfile;
        this.friendList = friendList;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SteamDtos.SteamUserDto getSteamProfile() {
        return steamProfile;
    }

    public void setSteamProfile(SteamDtos.SteamUserDto steamProfile) {
        this.steamProfile = steamProfile;
    }

    public List<FriendDto> getFriendList() {
        return friendList;
    }

    public void setFriendList(List<FriendDto> friendList) {
        this.friendList = friendList;
    }
}
