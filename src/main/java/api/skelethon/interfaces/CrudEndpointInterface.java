package api.skelethon.interfaces;

import api.models.BaseModel;

public interface CrudEndpointInterface {
    Object post(BaseModel model);
    Object get();
    Object get(long id, String param);
    Object put(BaseModel model);
    Object delete(long id);
}
