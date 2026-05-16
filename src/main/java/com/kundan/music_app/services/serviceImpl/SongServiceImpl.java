package com.kundan.music_app.services.serviceImpl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.kundan.music_app.entity.Song;
import com.kundan.music_app.entity.User;
import com.kundan.music_app.exception.ResourceNotFoundException;
import com.kundan.music_app.mapper.SongMapper;
import com.kundan.music_app.repository.SongRepository;
import com.kundan.music_app.repository.UserRepository;
import com.kundan.music_app.response.SongResponseDto;
import com.kundan.music_app.services.service.SongService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SongServiceImpl implements SongService {

    private final Cloudinary cloudinary;
    private final SongRepository songRepository;
    private final UserRepository userRepository;


    @Override
    public String uploadSong(MultipartFile file, String title,String description,String singerName,String userEmail) throws IOException {
        Map uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                Map.of("resource_type", "audio")
        );
        String url = (String) uploadResult.get("secure_url");
        String publicId = (String) uploadResult.get("public_id");

        User user = userRepository.findByEmail(userEmail).orElseThrow(()->new ResourceNotFoundException("user not found with this email "+userEmail));



        Song song= Song.builder()
                .user(user)
                .title(title)
                .audioUrl(url)
                .publicId(publicId)
                .singerName(singerName)
                .description(description)
                .build();

        songRepository.save(song);
        return "song added successfully";
    }

    @Override
    public SongResponseDto EditSong(String songId,MultipartFile file, String title, String description,
                           String singerName, String userEmail) throws IOException {

        System.out.println("EDIT SONG SERVICE IMPLEMENTATION");

        System.out.println("file: "+file);
        System.out.println("title: "+title);
        System.out.println("description: "+description);
        System.out.println("singerName: "+singerName);
        System.out.println("userEmail: "+userEmail);

        Song song = songRepository.findById(songId).orElseThrow(
                ()->new ResourceNotFoundException("song not found"));

        User user = userRepository.findByEmail(userEmail).orElseThrow(()->new ResourceNotFoundException("user not found with this email "+userEmail));


        if(file!=null && !file.isEmpty()){
            cloudinary.uploader().destroy(song.getPublicId(),ObjectUtils.emptyMap());

            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    Map.of("resource_type", "audio")
            );
            String audioUrl = (String) uploadResult.get("secure_url");
            String publicId = (String) uploadResult.get("public_id");

            song.setAudioUrl(audioUrl);
            song.setPublicId(publicId);
        }

        if(user!=null){
            song.setUser(user);
        }

        if(!title.isBlank() && title!=null){
            song.setTitle(title);
        }

        if(!description.isBlank() && description!=null){
            song.setDescription(description);
        }
        if(!singerName.isBlank() && singerName!=null){
            song.setSingerName(singerName);
        }

        songRepository.save(song);
        return SongMapper.toDto(song);
    }

    @Override
    public List<SongResponseDto> getAllSongs() {
        List<Song> songs = songRepository.findAll();
        return SongMapper.toDtoList(songs);
    }

    @Override
    public String deleteSong(String songId) throws IOException{

        Song song = songRepository.findById(songId).orElseThrow(
                ()->new ResourceNotFoundException("song not found"));

        if (song.getPublicId() != null) {
            cloudinary.uploader().destroy(
                    song.getPublicId(),
                    ObjectUtils.emptyMap()
            );
        }

        songRepository.delete(song);

        return "song deleted successfully";
    }
}
