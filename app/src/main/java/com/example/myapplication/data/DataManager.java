package com.example.myapplication.data;

import android.content.Context;
import com.example.myapplication.model.VolleyballItem;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DataManager {
    private static final String FILE_NAME = "volleyball_items.json";
    private static DataManager instance;
    private final Context context;
    private final List<VolleyballItem> itemList = new ArrayList<>();
    private final List<DataChangeListener> listeners = new ArrayList<>();

    public interface DataChangeListener {
        void onDataChanged();
    }

    private DataManager(Context context) {
        this.context = context.getApplicationContext();
        loadData();
    }

    public static synchronized DataManager getInstance(Context context) {
        if (instance == null) {
            instance = new DataManager(context);
        }
        return instance;
    }

    public void addListener(DataChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(DataChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (DataChangeListener listener : new ArrayList<>(listeners)) {
            listener.onDataChanged();
        }
    }

    private void loadData() {
        itemList.clear();
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            initDefaultData();
            saveData();
            return;
        }

        try (FileInputStream fis = context.openFileInput(FILE_NAME)) {
            byte[] buffer = new byte[(int) file.length()];
            int read = fis.read(buffer);
            if (read > 0) {
                String jsonStr = new String(buffer, "UTF-8");
                JSONArray jsonArray = new JSONArray(jsonStr);
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    VolleyballItem item = new VolleyballItem();
                    item.setId(obj.getString("id"));
                    item.setTitle(obj.getString("title"));
                    item.setCategory(obj.getString("category"));
                    item.setShortDescription(obj.getString("shortDescription"));
                    item.setLongDescription(obj.getString("longDescription"));
                    item.setExtraInfo(obj.getString("extraInfo"));
                    item.setRating((float) obj.getDouble("rating"));
                    item.setFavorite(obj.getBoolean("isFavorite"));
                    item.setFeatured(obj.getBoolean("isFeatured"));
                    itemList.add(item);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            initDefaultData();
            saveData();
        }
    }

    public void saveData() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (VolleyballItem item : itemList) {
                JSONObject obj = new JSONObject();
                obj.put("id", item.getId());
                obj.put("title", item.getTitle());
                obj.put("category", item.getCategory());
                obj.put("shortDescription", item.getShortDescription());
                obj.put("longDescription", item.getLongDescription());
                obj.put("extraInfo", item.getExtraInfo());
                obj.put("rating", item.getRating());
                obj.put("isFavorite", item.isFavorite());
                obj.put("isFeatured", item.isFeatured());
                jsonArray.put(obj);
            }

            try (FileOutputStream fos = context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE)) {
                fos.write(jsonArray.toString(2).getBytes("UTF-8"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initDefaultData() {
        // Category 1: Igralci (Players / Positions)
        itemList.add(new VolleyballItem(
                "Podajalec (Setter)",
                "Igralci",
                "Organizator napada, ki pripravlja žoge napadalcem.",
                "Podajalec je ključni igralec na igrišču, primerljiv s kvartbekom v ameriškem nogometu ali organizatorjem igre v košarki. Njegova naloga je, da po sprejemu z zanesljivo in natančno podajo pripravi žogo za zaključek napada.",
                "Taktični podatek: Igra s taktoriko 5-1 ali 4-2. Zahteva visoko raven preudarnosti in hitrega odločanja.",
                4.9f, true, true
        ));
        itemList.add(new VolleyballItem(
                "Sprejemalec (Outside Hitter)",
                "Igralci",
                "Vsestranski igralec za sprejem servisa in napad z levega krila.",
                "Sprejemalec-napadalec (tudi zunanji napadalec) je eden najbolj obremenjenih igralcev. Sodeluje pri obrambi in sprejemu servisa ter izvaja napade z lecega krila in iz zadnje linije (t.i. pipe napad).",
                "Prostorska pozicija: Pozicija 4 v sprednji liniji in pozicija 6 ali 5 v zadnji liniji.",
                4.7f, false, true
        ));
        itemList.add(new VolleyballItem(
                "Srednji bloker (Middle Blocker)",
                "Igralci",
                "Specialist za blokiranje in hitre napade na sredini mreže.",
                "Srednji bloker je običajno najvišji igralec v ekipi. Njegova prva prioriteta je postavljanje bloka proti nasprotnikovim napadalcem ter hitri napadi tik nad podajalčevimi rokami (t.i. tempo 1 ali penala).",
                "Fizične zahteve: Izjemen odriv, dolge roke in hitro stransko gibanje ob mreži.",
                4.5f, false, false
        ));
        itemList.add(new VolleyballItem(
                "Korektor (Opposite Hitter)",
                "Igralci",
                "Glavni napadalec ekipe, ki napada z desne strani.",
                "Korektor stoji po diagonali podajalca. Običajno ne sodeluje pri sprejemu servisa, ampak je osredotočen na močne napade z desnega krila (pozicija 2) in iz zadnje linije (pozicija 1).",
                "Zanimivost: Običajno doseže največje število točk na tekmi.",
                4.8f, true, false
        ));
        itemList.add(new VolleyballItem(
                "Prosti igralec (Libero)",
                "Igralci",
                "Obrambni specialist v drugačni barvi dresa.",
                "Libero je specialist za sprejem servisa in obrambo v polju. Nosi dres drugačne barve, ne sme napadati nad višino mreže, servirati ali blokirati. Lahko se prosto menja s srednjimi blokerji v zadnji liniji.",
                "Pravilo: Uveljavljen leta 1998 z namenom podaljšanja izmenjav žoge v odbojki.",
                4.6f, true, true
        ));

        // Category 2: Tehnike (Techniques)
        itemList.add(new VolleyballItem(
                "Zgornja podaja (Setting)",
                "Tehnika podaje žoge s prsti nad glavo.",
                "Zgornja podaja z obema rokama nad glavo zahteva mehkobo prstov, natančno postavitev telesa pod žogo in koordinacijo celotnega telesa za usmerjanje žoge napadalcu.",
                "Ključne točke: Oblikovanje košarice s prsti, simetričen dotik žoge ter iztegnitev komolcev in kolen.",
                "Zahtevnost: Osnovna elementarna tehnika vsakega odbojkarskega treninga.",
                4.3f, false, false
        ));
        itemList.add(new VolleyballItem(
                "Spodnji odboj (Bumping / Digging)",
                "Osnovna tehnika sprejemanja servisa in obrambe.",
                "Spodnji odboj se izvaja z iztegnjenima podlaktema, ki tvorita stabilno odbojno ploskev (t.i. platformo). Uporablja se za obrambo močnih udarcev in sprejem servisa.",
                "Ključne točke: Ravna platforma podlakti, pokrčena kolena in težišče telesa naprej.",
                "Zahtevnost: Ključna tehnika za stabilnost celotne ekipe.",
                4.5f, true, true
        ));
        itemList.add(new VolleyballItem(
                "Skok servis (Jump Serve)",
                "Agresiven servis s zaletom in močnim udarcem v skoku.",
                "Skok servis združuje elemente napadalnega udarca in servisa. Igralec vrže žogo visoko predse, naredi zalet ter v najvišji točki skoka udari žogo preko mreže z veliko hitrostjo ali rotacijo.",
                "Vrste: Rotacijski močan skok servis (Spin serve) in lebdeči skok servis (Float serve).",
                "Zahtevnost: Napredna tehnika z visokim tveganjem in visoko nagrado.",
                4.9f, false, true
        ));
        itemList.add(new VolleyballItem(
                "Napadalni udarec (Spike / Smash)",
                "Močan zaključni udarec žoge skozi mrežo v nasprotnikovo polje.",
                "Napadalni udarec se sestoji iz štirih faz: zalet, odriv, zamah z roko in udarec žoge na najvišji točki ter varen pristanek. Zahteva odlično tajming in eksplozivnost.",
                "Taktika: Udarec po diagonali, po liniji ali plasirana žoga preko bloka (skrajšana žoga).",
                "Zahtevnost: Atraktivna tehnika za doseganje direktnih točk.",
                4.8f, false, false
        ));
        itemList.add(new VolleyballItem(
                "Blokiranje (Blocking)",
                "Prva obrambna linija ob mreži pred nasprotnikovim napadom.",
                "Blokiranje izvaja eden, dva ali trije igralci ob mreži. Igralci skočijo z iztegnjenima rokama preko mreže, da zaprejo kot napada nasprotniku ali odbijejo žogo nazaj v njegovo polje.",
                "Oblike: Enojni blok, dvojni blok, trojni blok.",
                "Zahtevnost: Potreben pravilen tajming skoka in postavitev dlanij nad mrežo.",
                4.4f, false, false
        ));

        // Category 3: Turnirji (Tournaments)
        itemList.add(new VolleyballItem(
                "CEV Liga prvakov (Champions League)",
                "Turnirji",
                "Najprestižnejše evropsko klubsko odbojkarsko tekmovanje.",
                "Ligo prvakov organizira Evropska odbojkarska konfederacija (CEV). V njej nastopajo najboljši klubi iz evropskih držav, tekmovanje pa se zaključi z velikim spektaklom 'Super Finals'.",
                "Zgodovina: Tekmovanje poteka že od leta 1959 pod različnimi imeni.",
                4.9f, true, true
        ));
        itemList.add(new VolleyballItem(
                "Svetovno prvenstvo FIVB",
                "Turnirji",
                "Največji mednarodni turnir odbojkarskih reprezentanc.",
                "Svetovno prvenstvo v organizaciji FIVB poteka na vsaka štiri leta. Na njem sodelujejo najboljše moške in ženske reprezentance s celega sveta.",
                "Zanimivost: Slovenska moška reprezentanca je na zadnjih prvenstvih krojila sam svetovni vrh.",
                4.8f, true, false
        ));
        itemList.add(new VolleyballItem(
                "Olimpijski odbojkarski turnir",
                "Turnirji",
                "Vrhunec športnega udejstvovanja reprezentanc na OI.",
                "Odbojka je postala uradni olimpijski šport leta 1964 v Tokiu. Zlata olimpijska medalja velja za najbolj cenjeno lovoriko v reprezentančni odbojki.",
                "Format: Na olimpijskem turnirju nastopa le 12 najboljših reprezentanc sveta.",
                5.0f, false, true
        ));
        itemList.add(new VolleyballItem(
                "Evropsko prvenstvo EuroVolley",
                "Turnirji",
                "Kontinentalni spopad najboljših evropskih ekip.",
                "EuroVolley poteka na vsaki dve leti. Slovenija je na tem tekmovanju osvojila več srebrnih in bronastih medalj ter navdušila domače in tuje navijače.",
                "Zgodovina: Prvo prvenstvo je potekalo leta 1948 v Rimu.",
                4.7f, false, false
        ));
        itemList.add(new VolleyballItem(
                "Odbojkarska Liga narodov (VNL)",
                "Turnirji",
                "Prestolnica poletnih spopadov svetovnih elnih reprezentanc.",
                "Volleyball Nations League (VNL) je letno tekmovanje 16 najboljših moških in ženskih reprezentanc, ki poteka skozi več vikend turnirjev po celotnem svetu ter se zaključi s zaključnim turnirjem osmerice.",
                "Format: Sodoben dinamičen format z velikim številom vrhunskih tekem.",
                4.6f, false, false
        ));
    }

    public List<VolleyballItem> getItems() {
        return new ArrayList<>(itemList);
    }

    public List<VolleyballItem> getItemsByCategory(String category) {
        List<VolleyballItem> result = new ArrayList<>();
        for (VolleyballItem item : itemList) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                result.add(item);
            }
        }
        return result;
    }

    public List<VolleyballItem> getFavorites() {
        List<VolleyballItem> result = new ArrayList<>();
        for (VolleyballItem item : itemList) {
            if (item.isFavorite()) {
                result.add(item);
            }
        }
        return result;
    }

    public List<VolleyballItem> getFeatured() {
        List<VolleyballItem> result = new ArrayList<>();
        for (VolleyballItem item : itemList) {
            if (item.isFeatured()) {
                result.add(item);
            }
        }
        return result;
    }

    public VolleyballItem getItemById(String id) {
        for (VolleyballItem item : itemList) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    public void addItem(VolleyballItem item) {
        itemList.add(0, item);
        saveData();
        notifyListeners();
    }

    public void updateItem(VolleyballItem updatedItem) {
        for (int i = 0; i < itemList.size(); i++) {
            if (itemList.get(i).getId().equals(updatedItem.getId())) {
                itemList.set(i, updatedItem);
                saveData();
                notifyListeners();
                return;
            }
        }
    }

    public void deleteItem(String id) {
        for (int i = 0; i < itemList.size(); i++) {
            if (itemList.get(i).getId().equals(id)) {
                itemList.remove(i);
                saveData();
                notifyListeners();
                return;
            }
        }
    }

    public void toggleFavorite(String id) {
        VolleyballItem item = getItemById(id);
        if (item != null) {
            item.setFavorite(!item.isFavorite());
            saveData();
            notifyListeners();
        }
    }

    public List<VolleyballItem> filterAndSort(List<VolleyballItem> source, String query, String sortOrder) {
        List<VolleyballItem> result = new ArrayList<>();
        String q = query == null ? "" : query.toLowerCase().trim();

        for (VolleyballItem item : source) {
            if (q.isEmpty() || item.getTitle().toLowerCase().contains(q) || item.getShortDescription().toLowerCase().contains(q)) {
                result.add(item);
            }
        }

        if ("name_asc".equalsIgnoreCase(sortOrder)) {
            Collections.sort(result, (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
        } else if ("name_desc".equalsIgnoreCase(sortOrder)) {
            Collections.sort(result, (a, b) -> b.getTitle().compareToIgnoreCase(a.getTitle()));
        } else if ("rating".equalsIgnoreCase(sortOrder)) {
            Collections.sort(result, (a, b) -> Float.compare(b.getRating(), a.getRating()));
        }

        return result;
    }
}