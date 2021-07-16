package com.example.eziprensas;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Comparator;

public class SortJsonArray implements Comparator<JSONObject> {

    @Override
    public int compare(JSONObject lhs, JSONObject rhs) {
        try {
            return lhs.getInt("SecuenciaProduccion") > rhs.getInt("SecuenciaProduccion") ? 1 : (lhs
                    .getInt("SecuenciaProduccion") < rhs.getInt("SecuenciaProduccion") ? -1 : 0);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return 0;

    }
}
