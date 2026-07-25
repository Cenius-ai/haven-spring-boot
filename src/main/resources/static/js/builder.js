// Haven — Survey Builder
// Drag-and-drop question builder with AJAX persistence.
(function () {
    const surveyId = window.SURVEY_ID || null;
    let questions = [];
    let nextTempId = -1;

    const canvas = document.getElementById('questionCanvas');
    const canvasEmpty = document.getElementById('canvasEmpty');
    const saveBtn = document.getElementById('saveSurveyBtn');
    const titleInput = document.getElementById('surveyTitle');
    const descInput = document.getElementById('surveyDescription');
    const publishCheck = document.getElementById('surveyPublished');

    // ── Load existing questions ──
    async function loadQuestions() {
        if (!surveyId) return;
        try {
            const res = await fetch('/api/surveys/' + surveyId + '/questions');
            if (res.ok) {
                questions = await res.json();
                renderAll();
            }
        } catch (err) {
            console.error('Failed to load questions:', err);
        }
    }

    // ── Render ──
    function renderAll() {
        canvas.querySelectorAll('.question-block-builder').forEach(el => el.remove());

        if (questions.length === 0) {
            canvasEmpty.style.display = '';
        } else {
            canvasEmpty.style.display = 'none';
            questions.forEach((q, idx) => {
                canvas.appendChild(createQuestionBlock(q, idx));
            });
        }
    }

    function createQuestionBlock(q, idx) {
        const block = document.createElement('div');
        block.className = 'question-block-builder';
        block.draggable = true;
        block.dataset.qid = q.id != null ? q.id : q._tid;
        block.dataset.index = idx;

        block.addEventListener('dragstart', onDragStart);
        block.addEventListener('dragend', onDragEnd);
        block.addEventListener('dragover', onDragOver);
        block.addEventListener('dragleave', onDragLeave);
        block.addEventListener('drop', onDrop);

        const isChoice = q.type === 'SELECT' || q.type === 'CHECKBOX' || q.type === 'RADIO';

        block.innerHTML = `
            <div class="qb-header">
                <span class="qb-drag-handle" title="Drag to reorder">
                    <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor" aria-hidden="true">
                        <circle cx="5" cy="3" r="1.5"/><circle cx="11" cy="3" r="1.5"/>
                        <circle cx="5" cy="8" r="1.5"/><circle cx="11" cy="8" r="1.5"/>
                        <circle cx="5" cy="13" r="1.5"/><circle cx="11" cy="13" r="1.5"/>
                    </svg>
                </span>
                <span class="qb-number">${idx + 1}.</span>
                <span class="qb-type-badge" style="font-size:0.75rem;font-weight:600;color:var(--text-muted);text-transform:uppercase">${q.type}</span>
            </div>
            <div class="qb-row">
                <div class="qb-field">
                    <label>Type</label>
                    <select class="qb-type-select">
                        <option value="TEXT" ${q.type === 'TEXT' ? 'selected' : ''}>Text</option>
                        <option value="TEXTAREA" ${q.type === 'TEXTAREA' ? 'selected' : ''}>Textarea</option>
                        <option value="SELECT" ${q.type === 'SELECT' ? 'selected' : ''}>Select</option>
                        <option value="CHECKBOX" ${q.type === 'CHECKBOX' ? 'selected' : ''}>Checkbox</option>
                        <option value="RADIO" ${q.type === 'RADIO' ? 'selected' : ''}>Radio</option>
                    </select>
                </div>
                <div class="qb-field">
                    <label>Label</label>
                    <input type="text" class="qb-label-input" value="${escHtml(q.label || '')}" placeholder="Question label" maxlength="300">
                </div>
            </div>
            <div class="qb-row ${isChoice ? '' : 'qb-row-full'}" style="${isChoice ? '' : 'display:none'}">
                <div class="qb-field qb-options-field">
                    <label>Options (comma-separated)</label>
                    <input type="text" class="qb-options-input" value="${escHtml(q.options || '')}" placeholder="Option A, Option B, Option C" maxlength="2000">
                </div>
                <div class="qb-field">
                    <label>Required</label>
                    <select class="qb-required-select">
                        <option value="false" ${!q.required ? 'selected' : ''}>Optional</option>
                        <option value="true" ${q.required ? 'selected' : ''}>Required</option>
                    </select>
                </div>
            </div>
            <div class="qb-row qb-row-full" style="${!isChoice ? '' : 'display:none'}">
                <div class="qb-field">
                    <label>Required</label>
                    <select class="qb-required-select">
                        <option value="false" ${!q.required ? 'selected' : ''}>Optional</option>
                        <option value="true" ${q.required ? 'selected' : ''}>Required</option>
                    </select>
                </div>
            </div>
            <div class="qb-actions">
                <button class="btn btn-ghost btn-sm btn-danger qb-delete-btn">Delete</button>
            </div>
        `;

        // Type change → show/hide options field
        const typeSelect = block.querySelector('.qb-type-select');
        const optionsRow = block.querySelector('.qb-options-field')?.closest('.qb-row');
        const requiredRowChoice = block.querySelectorAll('.qb-row')[1];
        const requiredRowSimple = block.querySelectorAll('.qb-row')[2];

        typeSelect.addEventListener('change', function () {
            const newType = this.value;
            const isChoiceNow = newType === 'SELECT' || newType === 'CHECKBOX' || newType === 'RADIO';
            if (isChoiceNow) {
                if (requiredRowChoice) requiredRowChoice.style.display = '';
                if (requiredRowSimple) requiredRowSimple.style.display = 'none';
                if (optionsRow) optionsRow.closest('.qb-row').style.display = '';
            } else {
                if (requiredRowChoice) requiredRowChoice.style.display = 'none';
                if (requiredRowSimple) requiredRowSimple.style.display = '';
                if (optionsRow) optionsRow.closest('.qb-row').style.display = 'none';
            }
            const q = findQ(q.id, q._tid);
            if (q) {
                q.type = newType;
                if (!isChoiceNow) q.options = null;
            }
        });

        // Delete
        block.querySelector('.qb-delete-btn').addEventListener('click', async function () {
            if (!confirm('Delete this question?')) return;
            const q = findQ(q.id, q._tid);
            if (q && q.id != null && q.id > 0) {
                await fetch('/api/questions/' + q.id, { method: 'DELETE' });
            }
            removeQ(q.id, q._tid);
        });

        // Bind input changes
        block.querySelector('.qb-label-input').addEventListener('input', function () {
            const q = findQ(q.id, q._tid);
            if (q) q.label = this.value;
        });
        block.querySelector('.qb-required-select').addEventListener('change', function () {
            const q = findQ(q.id, q._tid);
            if (q) q.required = this.value === 'true';
        });
        const optsInput = block.querySelector('.qb-options-input');
        if (optsInput) {
            optsInput.addEventListener('input', function () {
                const q = findQ(q.id, q._tid);
                if (q) q.options = this.value;
            });
        }

        return block;
    }

    function findQ(id, tid) {
        if (id != null && id > 0) return questions.find(q => q.id === id);
        return questions.find(q => q._tid === tid);
    }
    function removeQ(id, tid) {
        questions = questions.filter(q => {
            if (id != null && id > 0) return q.id !== id;
            return q._tid !== tid;
        });
        renderAll();
    }

    function escHtml(str) {
        if (!str) return '';
        return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }

    // ── Drag and Drop ──
    let dragSrcIndex = null;

    function onDragStart(e) {
        dragSrcIndex = parseInt(this.dataset.index);
        this.classList.add('dragging');
        e.dataTransfer.effectAllowed = 'move';
        e.dataTransfer.setData('text/plain', '');
    }

    function onDragEnd(e) {
        this.classList.remove('dragging');
        dragSrcIndex = null;
        canvas.querySelectorAll('.question-block-builder').forEach(el => el.classList.remove('drag-over'));
    }

    function onDragOver(e) {
        e.preventDefault();
        e.dataTransfer.dropEffect = 'move';
        const idx = parseInt(this.dataset.index);
        if (idx !== dragSrcIndex) {
            this.classList.add('drag-over');
        }
    }

    function onDragLeave(e) {
        this.classList.remove('drag-over');
    }

    function onDrop(e) {
        e.preventDefault();
        this.classList.remove('drag-over');
        const targetIndex = parseInt(this.dataset.index);
        if (dragSrcIndex != null && dragSrcIndex !== targetIndex) {
            const [moved] = questions.splice(dragSrcIndex, 1);
            questions.splice(targetIndex, 0, moved);
            renderAll();
            persistOrder();
        }
        dragSrcIndex = null;
    }

    // Allow drops from palette onto canvas empty area
    canvasEmpty.addEventListener('dragover', function (e) {
        e.preventDefault();
        this.classList.add('drag-over');
    });
    canvasEmpty.addEventListener('dragleave', function () {
        this.classList.remove('drag-over');
    });
    canvasEmpty.addEventListener('drop', function (e) {
        e.preventDefault();
        this.classList.remove('drag-over');
        const type = e.dataTransfer.getData('text/plain');
        if (type) {
            addQuestion(type);
        }
    });

    // Palette items: start drag
    document.querySelectorAll('.palette-item').forEach(item => {
        item.addEventListener('dragstart', function (e) {
            e.dataTransfer.setData('text/plain', this.dataset.type);
            e.dataTransfer.effectAllowed = 'copy';
            this.classList.add('dragging');
        });
        item.addEventListener('dragend', function () {
            this.classList.remove('dragging');
        });
    });

    async function addQuestion(type) {
        const q = {
            _tid: nextTempId--,
            type: type,
            label: '',
            options: (type === 'SELECT' || type === 'CHECKBOX' || type === 'RADIO') ? '' : null,
            required: false,
            orderIndex: questions.length
        };

        if (surveyId) {
            try {
                const res = await fetch('/api/surveys/' + surveyId + '/questions', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(q)
                });
                if (res.ok) {
                    const saved = await res.json();
                    questions.push(saved);
                } else {
                    questions.push(q);
                }
            } catch (err) {
                questions.push(q);
            }
        } else {
            questions.push(q);
        }
        renderAll();
    }

    async function persistOrder() {
        if (!surveyId) return;
        const ids = questions.filter(q => q.id != null && q.id > 0).map(q => q.id);
        if (ids.length < 2) return;
        try {
            await fetch('/api/questions/reorder', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(ids)
            });
        } catch (err) {
            console.error('Failed to persist order:', err);
        }
    }

    // ── Save Survey ──
    saveBtn.addEventListener('click', async function () {
        const title = titleInput.value.trim();
        if (!title) {
            alert('Please enter a survey title.');
            return;
        }

        const payload = {
            title: title,
            description: descInput.value.trim(),
            published: publishCheck.checked
        };

        try {
            let sId = surveyId;
            if (!sId) {
                // Create new
                const res = await fetch('/api/surveys', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
                if (!res.ok) throw new Error('Failed to create survey');
                const created = await res.json();
                sId = created.id;
            } else {
                // Update
                await fetch('/api/surveys/' + sId, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
            }

            // Save all questions
            for (const q of questions) {
                const qPayload = {
                    type: q.type,
                    label: q.label || 'Untitled',
                    options: q.options || null,
                    required: q.required
                };

                if (q.id != null && q.id > 0) {
                    await fetch('/api/questions/' + q.id, {
                        method: 'PUT',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(qPayload)
                    });
                } else if (sId) {
                    const res = await fetch('/api/surveys/' + sId + '/questions', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({ ...qPayload, orderIndex: questions.indexOf(q) })
                    });
                    if (res.ok) {
                        const saved = await res.json();
                        q.id = saved.id;
                        q._tid = undefined;
                    }
                }
            }

            // Persist order
            await persistOrder();

            // Redirect to edit page if it was new
            if (!surveyId) {
                window.location.href = '/surveys/' + sId + '/edit';
            } else {
                window.location.reload();
            }
        } catch (err) {
            console.error('Save failed:', err);
            alert('Failed to save survey. Please try again.');
        }
    });

    // ── Init ──
    loadQuestions();
})();
