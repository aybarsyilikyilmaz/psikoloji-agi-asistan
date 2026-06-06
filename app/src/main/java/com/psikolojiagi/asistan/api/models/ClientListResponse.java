package com.psikolojiagi.asistan.api.models;

import java.util.List;

public class ClientListResponse {
    public int code;
    public List<ClientLinkItem> data;

    public static class ClientLinkItem {
        public String _id;
        public String status;
        public boolean moodSharingEnabled;
        public ClientUser clientId;
        public String linkedAt;
        public String createdAt;
    }

    public static class ClientUser {
        public String _id;
        public String fname;
        public String lname;
        public String email;
    }
}
