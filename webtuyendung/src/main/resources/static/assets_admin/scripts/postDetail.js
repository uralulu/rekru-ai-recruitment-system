

function openModal(tdElement) {
    const candidateId = tdElement.getAttribute('data-id');

    fetch(`/api/candidate/${candidateId}`, {
        headers: {
            'Content-Type': 'application/json'
        }
    })
        .then(response => response.json())
        .then(data => {
            document.getElementById("detailSendId").textContent = data.id;
            document.getElementById("detailSendFullname").textContent = data.fullName;
            document.getElementById("detailSendPhoneNumber").textContent = data.phoneNumber;
            document.getElementById("detailSendEmail").textContent = data.email;
            document.getElementById("detailSendCvFile").innerHTML = `<a href="${data.cvFile}" target="_blank">CV ứng viên</a>`;
            document.getElementById("detailSendSource").textContent = data.source;
            document.getElementById("detailSendIntroducer").textContent = data.introducer;
            document.getElementById("detailSendRound").textContent = data.round;
            document.getElementById("detailSendInterviewSchedule").textContent = data.interviewSchedule || "Chưa có lịch phỏng vấn";
            document.getElementById("detailSendUpdatedAt").textContent = data.updatedAt;
            document.getElementById("detailSendStatus").textContent = data.candidateStatus;
            document.getElementById("detailSendCvEvaluation").textContent = data.cVEvaluationStatus;

            let commentsHtml = "";
            data.commentDtos.forEach(comment => {
                commentsHtml += `
                    <div class="comment">
                        <p><strong>${comment.reviewerName}:</strong> ${comment.content}</p>
                        <p><small>Ngày tạo: ${comment.createdAt}</small></p>
                    </div>
                `;
            });

            document.getElementById("commentsSection").innerHTML = commentsHtml;
            document.getElementById("candidateIdSendComment").value = data.id;

            $('#detailSendModal').modal('show');
        })
        .catch(error => {
            console.error("Error fetching candidate details:", error);
        });
}

document.getElementById('sendComment').addEventListener('click', function (event) {
    event.preventDefault();

    const candidateId = document.getElementById('candidateIdSendComment').value;
    const content = document.getElementById('content').value;

    if (!content) {
        alert('Vui lòng nhập nội dung bình luận!');
        return;
    }

    const commentData = {
        candidateIdSendComment: candidateId,
        content: content
    };

    fetch('/hr/post/comment', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(commentData)
    })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                const newCommentHtml = `
                    <div class="comment">
                        <p><strong>${data.reviewerName}:</strong> ${data.content}</p>
                        <p><small>Ngày tạo: ${data.createdAt}</small></p>
                    </div>
                `;
                document.getElementById('commentsSection').innerHTML += newCommentHtml;

                document.getElementById('content').value = '';

                alert('Bình luận đã được gửi thành công!');
            } else {
                alert('Có lỗi xảy ra khi gửi bình luận. Vui lòng thử lại!');
            }
        })
        .catch(error => {
            console.error("Error posting comment:", error);
            alert('Có lỗi xảy ra. Vui lòng thử lại sau.');
        });
});



function openReviewModal(tdElement) {
    const id = tdElement.getAttribute('data-id');
    const name = tdElement.getAttribute('data-name');

    document.getElementById('candidateId').value = id;
    document.getElementById('name').value = name;
}


function openSendEmailModal(tdElement) {
    const id = tdElement.getAttribute('data-id');
    const email = tdElement.getAttribute('data-email');
    const name = tdElement.getAttribute('data-name');

    document.getElementById('sendEmailCandidateId').value = id;
    document.getElementById('sendEmailEmail').value = email;
    document.getElementById('sendEmailName').value = name;
}



function openScheduleModal(tdElement) {
    const id = tdElement.getAttribute('data-id');
    const email = tdElement.getAttribute('data-email');
    const position = tdElement.getAttribute('data-position');
    const name = tdElement.getAttribute('data-name');

    document.getElementById('candidateIdCreateSchedule').value = id;
    document.getElementById('schedulePosition').value = position;
    document.getElementById('scheduleCandidate').value = name;
}



function openChangeScheduleModal(tdElement) {
    const id = tdElement.getAttribute('data-id');
    const email = tdElement.getAttribute('data-email');
    const position = tdElement.getAttribute('data-position');
    const name = tdElement.getAttribute('data-name');
    const date = tdElement.getAttribute('data-date');
    const location = tdElement.getAttribute('data-location');
    const type = tdElement.getAttribute('data-type');
    const appId = tdElement.getAttribute('data-appId');

    document.getElementById('candidateIdChangeSchedule').value = id;
    document.getElementById('appIdChangeSchedule').value = appId;
    document.getElementById('changeSchedulePosition').value = position;
    document.getElementById('changeScheduleDateTime').value = date;
    document.getElementById('changeScheduleLocation').value = location;
    document.getElementById('changeScheduleCandidate').value = name;

    const selectType = document.getElementById('changeScheduleType');
    if (type) {
        selectType.value = type;
    } else {
        selectType.selectedIndex = 0;
    }

}



function openCancelScheduleModal(tdElement) {
    const id = tdElement.getAttribute('data-id');
    const appId = tdElement.getAttribute('data-appId');
    const date = tdElement.getAttribute('data-date');

    document.getElementById('candidateIdCancelSchedule').value = id;
    document.getElementById('appIdCancelSchedule').value = appId;
    document.getElementById('cancelAppointmentDate').value = date;
}




$(document).ready(function () {
    $('#candidateTable').on('change', '#candidateStatusSelect', function () {
        var candidateId = $(this).data('id');
        var candidateStatus = $(this).val();

        $.ajax({
            url: '/hr/post/candidate/updateStatus',
            type: 'POST',
            data: {
                id: candidateId,
                candidateStatus: candidateStatus
            },
            success: function (response) {
                console.log('Cập nhật trạng thái thành công');

            },
            error: function (error) {
                console.log('Có lỗi khi cập nhật trạng thái');
            }
        });
    });

    $('#candidateTable').on('change', '#roundChangeSelect', function () {
        var candidateId = $(this).data('id');
        var round = $(this).val();

        $.ajax({
            url: '/hr/post/candidate/updateRound',
            type: 'POST',
            data: {
                id: candidateId,
                round: round
            },
            success: function (response) {
                console.log('Cập nhật vòng thành công');

            },
            error: function (error) {
                console.log('Có lỗi khi cập nhật vòng');
            }
        });
    });
});





$('#searchInput, #roundSelect, #statusSelect').on('input change', function () {
    filterCandidates();
});

function filterCandidates() {
    var searchText = $('#searchInput').val().toLowerCase().trim();
    var round = $('#roundSelect').val().trim();
    var status = $('#statusSelect').val().trim();

    $('#candidateTable tbody tr').each(function () {
        var row = $(this);
        var fullName = row.find('td:nth-child(3)').text().toLowerCase().trim();
        var id = row.find('td:nth-child(2)').text().toLowerCase().trim();

        var roundText = row.find('td:nth-child(8) select').val().trim();
        var statusText = row.find('td:nth-child(9) select').val().trim();

        var matchesSearch = (id.indexOf(searchText) !== -1 || fullName.indexOf(searchText) !== -1);
        var matchesRound = (round === "" || roundText === round);
        var matchesStatus = (status === "" || statusText === status);

        if (matchesSearch && matchesRound && matchesStatus) {
            row.show();
        } else {
            row.hide();
        }
    });
}





$(document).ready(function () {
    $('.dropdown-item[data-target="#sendModal"]').click(function () {
        var candidateId = $(this).data('id');
        var candidateName = $(this).data('name');

        $('#candidateId').val(candidateId);
        $('#name').val(candidateName);

        $('#notes').val('');
    });
});


$('#selectAll').click(function () {
    var isChecked = $(this).prop('checked');
    $('input[name="candidateIds"]').prop('checked', isChecked);
});

$('#deleteSelectedBtn').click(function () {
    var selectedCandidates = [];
    $('input[name="candidateIds"]:checked').each(function () {
        selectedCandidates.push($(this).val());
    });

    if (selectedCandidates.length > 0) {
        $('#confirmModal').modal('show');

        $('#confirmDeleteBtn').click(function () {
            $.ajax({
                url: '/hr/post/candidate/delete',
                type: 'POST',
                data: {
                    candidateIds: selectedCandidates
                },
                success: function (response) {
                    alert(response);
                    location.reload();
                },
                error: function (xhr) {
                    alert('Lỗi: ' + xhr.responseText);
                }
            });
        });
    } else {
        alert('Vui lòng chọn ít nhất một ứng viên để xóa!');
    }
});
