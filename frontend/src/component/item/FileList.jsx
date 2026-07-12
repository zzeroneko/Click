const FileList = (props) => {
    const files = props.files || [];

    return (
        <div className="file-list">
            {files.map((file, index) => (
                <div key={index}>
                    <img src={file.name || file} alt={`상세이미지${index + 1}`} />
                </div>
            ))}
        </div>
    );
}

export default FileList;