package com.psikolojiagi.asistan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ExploreFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_explore, container, false);

        RecyclerView rvBlogs = view.findViewById(R.id.rvBlogs);
        rvBlogs.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<ExploreAdapter.BlogItem> blogItems = createBlogItems();
        ExploreAdapter adapter = new ExploreAdapter(blogItems);
        rvBlogs.setAdapter(adapter);

        return view;
    }

    private List<ExploreAdapter.BlogItem> createBlogItems() {
        List<ExploreAdapter.BlogItem> items = new ArrayList<>();

        items.add(new ExploreAdapter.BlogItem(
                "KAYGI",
                "Kaygı ile Başa Çıkmanın 5 Etkili Yolu",
                "Günlük hayatta kaygıyı azaltmak için bilimsel olarak kanıtlanmış stratejiler...",
                "Dr. Elif Yılmaz",
                "4 dk"
        ));

        items.add(new ExploreAdapter.BlogItem(
                "İLİŞKİLER",
                "Sağlıklı İletişimin Temel Taşları",
                "Partnerinizle daha derin bağ kurmanın ve çatışmaları yapıcı çözmenin yolları...",
                "Psk. Ahmet Kaya",
                "6 dk"
        ));

        items.add(new ExploreAdapter.BlogItem(
                "STRES",
                "İş Yerinde Tükenmişlik Sendromu",
                "Burnout belirtilerini erken fark etmek ve önlem almak için pratik öneriler...",
                "Dr. Zeynep Arslan",
                "5 dk"
        ));

        items.add(new ExploreAdapter.BlogItem(
                "ÖZGÜVEN",
                "Özgüveni Güçlendiren Günlük Alışkanlıklar",
                "Küçük ama tutarlı adımlarla kendinize olan inancınızı artırmanın bilimsel yolları...",
                "Psk. Can Demir",
                "3 dk"
        ));

        items.add(new ExploreAdapter.BlogItem(
                "UYKU",
                "Kaliteli Uyku İçin Gece Rutini",
                "Uyku hijyenini iyileştirmek ve derin uykuya geçişi kolaylaştırmak için ipuçları...",
                "Dr. Selin Öztürk",
                "4 dk"
        ));

        items.add(new ExploreAdapter.BlogItem(
                "FARKINDALIK",
                "Mindfulness: Anı Yaşamanın Gücü",
                "Farkındalık meditasyonu ile stres azaltma ve duygusal düzenleme teknikleri...",
                "Psk. Deniz Acar",
                "7 dk"
        ));

        return items;
    }
}
